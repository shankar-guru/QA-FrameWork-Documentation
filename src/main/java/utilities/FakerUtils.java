package utilities;

import com.github.javafaker.Faker;

public class FakerUtils {

	
	private static final Faker faker = new Faker();

	// Name
	public static String getName() {
		return faker.name().fullName();
	}

	public static String getFirstName() {
		return faker.name().firstName();
	}

	public static String getLastName() {
		return faker.name().lastName();
	}

	// Contact details
	public static String getEmail() {
		return "testing" + System.currentTimeMillis() + "@gmail.com";
	}

	public static String getPhoneNumber() {
		return "9" + faker.number().digits(9);
	}

	// Address
	public static String getAddress() {
		return faker.address().fullAddress();
	}

	public static String getStreetAddress() {
		return faker.address().streetAddress();
	}

	public static String getCity() {
		return faker.address().city();
	}

	public static String getState() {
		return faker.address().state();
	}

	public static String getZipCode() {
		return faker.address().zipCode();
	}

	// Professional details
	public static String getCompanyName() {
		return faker.company().name();
	}

	public static String getJobTitle() {
		return faker.job().title();
	}

//	    Date
	public static String getCurrentDate() {
		return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
	}

	public static String getFutureDate() {
		return faker.date().future(10, java.util.concurrent.TimeUnit.DAYS).toString();
	}

	public static String getPastDate() {
		return faker.date().past(10, java.util.concurrent.TimeUnit.DAYS).toString();
	}

}
