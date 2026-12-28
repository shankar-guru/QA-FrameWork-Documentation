# Mobile Automation Framework

## 1. Project Overview

This project is designed to automate mobile application testing using Appium with Java. It follows the Behaviour-Driven Development (BDD) approach using Cucumber and TestNG.

The framework uses the Page Object Model (POM) design pattern to maintain reusable, scalable, and maintainable automation scripts.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java | Programming Language |
| Appium | Mobile Automation |
| Selenium WebDriver | Element Interaction |
| Cucumber | BDD Framework |
| TestNG | Test Execution |
| Maven | Dependency Management |
| Allure | Test Reporting |
| Eclipse IDE | Development Environment |
| Android Studio | Emulator Management |

## 3. Framework Architecture

The framework follows the Page Object Model (POM) architecture.

- **Feature Files:** Define test scenarios using Gherkin syntax.
- **Step Definitions:** Implement the steps defined in feature files.
- **Page Classes:** Maintain mobile application locators and page actions.
- **Utilities:** Provide reusable methods for element interactions.
- **Hooks:** Manage test setup and teardown.
- **Driver Manager:** Initialize and manage the Appium driver.
- **Test Runner:** Configure and execute Cucumber scenarios.

## 4. Project Structure

```text
MobileHybridFrameWork-TestNG
│
├── src
│   ├── main
│   │   └── java
│   │       ├── base
│   │       ├── pages
│   │       ├── utilities
│   │       └── driver
│   │
│   └── test
│       ├── java
│       │   ├── hooks
│       │   ├── stepDefintion
│       │   └── testRunner
│       │
│       └── resources
│           └── features
│
├── allure-results
├── allure-report
├── target
├── pom.xml
├── testng.xml
└── README.md
```

### Utilities

Contains reusable framework utilities and configuration handling.

Responsibilities:
- Element interaction methods.
- Explicit wait operations.
- Window and tab handling.
- Dropdown handling.
- File upload and download.
- Screenshot and browser utility operations.
- Configuration property reading.

### FakerUtils
FakerUtils is a reusable test data generation utility developed using the Java Faker library.

It generates dynamic and realistic-looking test data to avoid hardcoding test values in automation scripts.

Faker generates a brand-new random value every time you call it, so calling FakerUtils.getUniqueEmail() twice creates two completely different users instead of triggering a "User already registered" error. To test duplicate registration, you must call Faker once, save that value in a variable, and pass that saved variable into both registration attempts.

Available FakerUtils methods:
| Method    | 	Purpose    |
|---|---|
| getName() | Generates a full name |
| getFirstName() |	Generates a first name |
| getLastName()	| Generates a last name |
| getEmail() |	Generates a timestamp-based email address |
| getPhoneNumber() | Generates a 10-digit phone number starting with 9 |
| getAddress() | Generates a full address |
| getStreetAddress() |	Generates a street address |
| getCity()	| Generates a city |
| getState() |	Generates a state |
| getZipCode()	| Generates a ZIP code |
| getCompanyName() | Generates a company name |
| getJobTitle()	| Generates a job title |

Usage:

@When("user enters registration details")

public void user_enters_registration_details() {

    String name = FakerUtils.getName();
    String email = FakerUtils.getEmail();
    String phone = FakerUtils.getPhoneNumber();

    registrationPage.enterName(name);
    registrationPage.enterEmail(email);
    registrationPage.enterPhone(phone);
}
### EmailUtils

EmailUtils is a reusable email handling utility developed using Jakarta Mail and Jsoup libraries.

It retrieves OTPs from Gmail using the IMAP protocol and supports automated email-based OTP verification during registration, login and authentication testing.

Responsibilities:

- Connecting to Gmail using secure IMAP.

- Capturing the mailbox state before requesting an OTP.

- Retrieving newly received OTP emails using unique message IDs (UID).

- Filtering emails based on sender address and subject.

- Extracting six-digit OTPs from plain-text and HTML emails.

- Polling the mailbox until the OTP is received or the timeout is reached.

- Preventing the retrieval of previously received OTPs using the captured mailbox state.

Available EmailUtils methods:

| Method | Purpose |
| --- | ---| 
|captureMailboxState() | Captures the current mailbox UID and UID validity |
| getOTP() | Retrieves the latest matching OTP received after capturing the mailbox state |


### Required libraries:

Jakarta Mail – Email connection and retrieval.

Jsoup – HTML email content parsing.

Environment configuration:

Configure the following environment variables before execution:

| Variable | Purpose |
| --- | ---|
|GMAIL_EMAIL | Gmail email address |
|GMAIL_APP_PASSWORD | Gmail-generated app password |



Configure environment variables in Config properties:

 GMAIL_EMAIL "your-email@gmail.com"
GMAIL_APP_PASSWORD "your-app-password"


Usage:

@When("user verifies email OTP")
public void user_verifies_email_otp() throws Exception {

    EmailUtils.MailboxState mailboxState =
        EmailUtils.captureMailboxState();

    loginPage.clickSendOTP();
    String otp = EmailUtils.getOTP(
        mailboxState,
        "sender@example.com",
        "Welcome, OTP received",
        60
    );

    loginPage.enterOTP(otp);
    loginPage.clickVerifyOTP();
}

 //    otp sender mail --sender@gmail.com
 
//		Mail subject =Welcom,OTP recived 

//		Timeout for fetching otp = 60 sec


Guidelines:

- Always capture the mailbox state before requesting an OTP.

- Use the actual sender email address and subject.

- Never hardcode Gmail credentials or app passwords.

- Use dedicated test email accounts for automation.

- Use separate email accounts or reliable email correlation for parallel execution.

- Capture a new mailbox state for every OTP request.

## 5. Prerequisites

Install and configure the following tools before executing the framework:

1. Java JDK
2. Eclipse IDE
3. Apache Maven
4. Node.js and npm
5. Appium Server
6. Android Studio
7. Android SDK
8. Android Emulator or Physical Android Device
9. Allure Command Line

## 6. Environment Configuration

Before execution, configure the following details:

- Appium Server URL
- Android Device Name
- Platform Name
- Platform Version
- Application APK path
- Application Package
- Application Activity

Ensure that the Android emulator or physical device is connected and accessible.

Verify the device connection:

```bash
adb devices
```

Verify Appium installation:

```bash
appium --version
```

## 7. Dependency Installation

Navigate to the project root directory and execute:

```bash
mvn clean install
```

This command downloads the required Maven dependencies and builds the project.

## 8. Test Execution

### Execute through Maven

```bash
mvn clean test
```

### Execute through TestNG

1. Open the project in Eclipse.
2. Locate `testng.xml`.
3. Right-click the file.
4. Select Run As → TestNG Suite.

## 9. Failed Scenario Execution

The framework supports failed scenario reruns using the configured Cucumber rerun mechanism.

Execute the TestNG suite to run the configured initial and failed-scenario runners.

Check the configured failed-scenario file under the `target` directory.

## 10. Allure Reporting

Allure is used to generate detailed test execution reports.

### Step 1: Generate Allure Report

```bash
npx allure generate ./allure-results --clean
```

### Allure Report Includes

- Total test cases
- Passed test cases
- Failed test cases
- Execution details
- Failure information
- Screenshots and attachments (when configured)

## 11. Test Coverage

The framework can be used to automate mobile application scenarios such as:

- Login and Logout
- Dashboard Validation
- Navigation
- Form Validation
- User Interaction
- Functional Workflows

Actual automation coverage depends on the implemented feature files and test scripts.

## 12. Best Practices

- Follow Page Object Model principles.
- Maintain reusable utility methods.
- Avoid hardcoding test data.
- Use meaningful test case and scenario names.
- Maintain proper locator strategies.
- Capture screenshots for failed scenarios.
- Keep test data and configuration separate.
- Update test documentation when scenarios change.

## 13. Reporting and Test Evidence

Maintain execution reports and supporting evidence for each test cycle.

Recommended evidence:
- Allure execution report
- Failure screenshots
- Test execution logs
- Defect references
- Test execution summary

## 14. Maintained By

**QA Automation Team**

Project: Mobile Automation Framework

Framework: Appium + Java + Cucumber + TestNG
