package ai.withtatva.connect.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page object for Tatva Connect's phone-number and WhatsApp OTP login modal. */
public class LoginPage extends BasePage {
    private final By loginButton = By.xpath("//button[normalize-space()='Log in']");
    private final By loginDialog = By.xpath("//div[@role='dialog' and .//*[normalize-space()='Login']]");
    private final By phoneField = By.cssSelector("input[placeholder='10-digit mobile number']");
    private final By requestOtpButton = By.xpath("//button[contains(normalize-space(.),'Get OTP on WhatsApp')]");
    private final By otpField = By.cssSelector("input[placeholder='••••••']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the login modal from the homepage. */
    public LoginPage open() {
        click(loginButton);
        waitFor("timeout.seconds").until(ExpectedConditions.visibilityOfElementLocated(loginDialog));
        return this;
    }

    /** Enters a test phone number without storing it in source code. */
    public LoginPage enterPhoneNumber(String phoneNumber) {
        WebElement field = visible(phoneField);
        String normalizedPhoneNumber = phoneNumber.replaceAll("[^0-9]", "");
        if (normalizedPhoneNumber.startsWith("91") && normalizedPhoneNumber.length() == 12) {
            normalizedPhoneNumber = normalizedPhoneNumber.substring(2);
        } else if (normalizedPhoneNumber.startsWith("0") && normalizedPhoneNumber.length() == 11) {
            normalizedPhoneNumber = normalizedPhoneNumber.substring(1);
        }
        if (!normalizedPhoneNumber.matches("[6-9][0-9]{9}")) {
            throw new IllegalArgumentException(
                    "TEST_PHONE must be a valid 10-digit Indian mobile number");
        }
        field.clear();
        field.sendKeys(normalizedPhoneNumber);
        return this;
    }

    /** Requests the WhatsApp OTP. The OTP must be supplied securely by the test runner/user. */
    public LoginPage requestOtp() {
        click(requestOtpButton);
        visible(otpField);
        return this;
    }

    /** Enters the six-digit OTP supplied by the test runner/user. */
    public LoginPage enterOtp(String otp) {
        WebElement field = visible(otpField);
        field.clear();
        field.sendKeys(otp);
        return this;
    }

    /** Enters the retrieved OTP and waits for the application to accept it. */
    public void verifyOtp(String otp) {
        enterOtp(otp);
        waitUntilLoggedIn();
    }

    /** Waits for automatic OTP verification and confirms that the account is logged in. */
    public void waitUntilLoggedIn() {
        waitFor("timeout.seconds").until(ExpectedConditions.invisibilityOfElementLocated(loginDialog));
    }

    /** Convenience flow; phone and OTP should come from environment/secure input, never hardcoded values. */
    public void loginWithOtp(String phoneNumber, String otp) {
        open();
        enterPhoneNumber(phoneNumber);
        requestOtp();
        verifyOtp(otp);
    }
}
