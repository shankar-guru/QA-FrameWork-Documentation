package utilities;

import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;

import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.UIDFolder;
import jakarta.mail.internet.InternetAddress;
import utilities.EmailUtils.MailboxState;

public class EmailUtils {

	

	private static final String HOST = "imap.gmail.com";
	private static final int PORT = 993;

	private static final String EMAIL = ConfigReader.getProperty("GMAIL_EMAIL");

	private static final String PASSWORD = ConfigReader.getProperty("GMAIL_APP_PASSWORD");

	private static final Pattern OTP_PATTERN = Pattern.compile("\\b\\d{6}\\b");

	private EmailUtils() {
	}

	public record MailboxState(long uid, long uidValidity) {
	}

	// Establish IMAP connection
	private static Store connect() throws Exception {

		if (EMAIL == null || PASSWORD == null) {
			throw new IllegalStateException("Email credentials are missing");
		}

		Properties props = new Properties();

		props.put("mail.store.protocol", "imaps");
		props.put("mail.imaps.ssl.enable", "true");
		props.put("mail.imaps.ssl.checkserveridentity", "true");
		props.put("mail.imaps.connectiontimeout", "10000");
		props.put("mail.imaps.timeout", "10000");

		Store store = Session.getInstance(props).getStore("imaps");

		store.connect(HOST, PORT, EMAIL, PASSWORD);

		return store;
	}

	// Capture mailbox state before requesting OTP
	public static MailboxState captureMailboxState() throws Exception {

		try (Store store = connect()) {

			Folder inbox = store.getFolder("INBOX");
			inbox.open(Folder.READ_ONLY);

			try {

				UIDFolder uidFolder = (UIDFolder) inbox;

				long latestUID = 0;

				int count = inbox.getMessageCount();

				if (count > 0) {

					latestUID = uidFolder.getUID(inbox.getMessage(count));
				}

				return new MailboxState(latestUID, uidFolder.getUIDValidity());

			} finally {
				inbox.close(false);
			}
		}
	}

	// Wait for newly received OTP
	public static String getOTP(MailboxState previous, String expectedSender, String expectedSubject,
			int timeoutSeconds) throws Exception {

		if (previous == null) {
			throw new IllegalArgumentException("Capture mailbox state before requesting OTP");
		}

		long deadline = System.currentTimeMillis() + (timeoutSeconds * 1000L);

		while (System.currentTimeMillis() < deadline) {

			String otp = fetchLatestOTP(previous, expectedSender, expectedSubject);

			if (otp != null && !otp.isBlank()) {
				return otp;
			}

			Thread.sleep(3000);
		}

		throw new RuntimeException("New OTP not received within " + timeoutSeconds + " seconds");
	}

	// Search for new matching emails
	private static String fetchLatestOTP(MailboxState previous, String expectedSender, String expectedSubject)
			throws Exception {

		try (Store store = connect()) {

			Folder inbox = store.getFolder("INBOX");
			inbox.open(Folder.READ_ONLY);

			try {

				UIDFolder uidFolder = (UIDFolder) inbox;

				if (uidFolder.getUIDValidity() != previous.uidValidity()) {

					throw new IllegalStateException("Mailbox UID validity changed");
				}

				Message[] messages = uidFolder.getMessagesByUID(previous.uid() + 1, UIDFolder.LASTUID);

				Message latestMessage = null;

				long latestUID = previous.uid();

				for (Message message : messages) {

					if (message == null) {
						continue;
					}

					long currentUID = uidFolder.getUID(message);

					// Ignore previous emails
					if (currentUID <= latestUID) {
						continue;
					}

					// Validate subject
					if (!expectedSubject.equalsIgnoreCase(message.getSubject())) {
						continue;
					}

					// Validate sender
					if (!isExpectedSender(message, expectedSender)) {
						continue;
					}

					latestMessage = message;
					latestUID = currentUID;
				}

				if (latestMessage == null) {
					return null;
				}

				String body = getMessageBody(latestMessage);

				Matcher matcher = OTP_PATTERN.matcher(body);

				if (matcher.find()) {
					return matcher.group();
				}

				return null;

			} finally {
				inbox.close(false);
			}
		}
	}

	// Validate sender email address
	private static boolean isExpectedSender(Message message, String expectedSender) throws MessagingException {

		Address[] addresses = message.getFrom();

		if (addresses == null) {
			return false;
		}

		for (Address address : addresses) {

			if (address instanceof InternetAddress sender && expectedSender.equalsIgnoreCase(sender.getAddress())) {

				return true;
			}
		}

		return false;
	}

	// Extract readable email content
	private static String getMessageBody(Part part) throws Exception {

		if (part.isMimeType("text/plain")) {
			return (String) part.getContent();
		}

		if (part.isMimeType("text/html")) {

			return Jsoup.parse((String) part.getContent()).text();
		}

		if (part.isMimeType("multipart/*")) {

			Multipart multipart = (Multipart) part.getContent();

			StringBuilder body = new StringBuilder();

			for (int i = 0; i < multipart.getCount(); i++) {

				BodyPart bodyPart = multipart.getBodyPart(i);

				if (Part.ATTACHMENT.equalsIgnoreCase(bodyPart.getDisposition())) {
					continue;
				}

				body.append(getMessageBody(bodyPart)).append(" ");
			}

			return body.toString();
		}

		return "";
	}
}
