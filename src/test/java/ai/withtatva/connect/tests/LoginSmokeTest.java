package ai.withtatva.connect.tests;

import ai.withtatva.connect.base.BaseTest;
import ai.withtatva.connect.base.Config;
import ai.withtatva.connect.base.OtpApiClient;
import ai.withtatva.connect.pages.BookingPage;
import ai.withtatva.connect.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Smoke test for the phone-number and WhatsApp OTP login flow. */
public class LoginSmokeTest extends BaseTest {
    @Test
    public void userCanLoginThenHomePageLoads() {
        String phoneNumber = Config.get("test.phone");
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing test phone number; set test.phone in ignored config.local.properties, " +
                    "TEST_PHONE, or -Dtest.phone=<number>");
        }
        LoginPage login = new LoginPage(driver)
                .open()
                .enterPhoneNumber(phoneNumber)
                .requestOtp();

        String otp = Config.get("test.otp");
        if (otp == null || otp.isBlank() || otp.startsWith("replace-with-")) {
            otp = OtpApiClient.fetchPendingOtp(phoneNumber);
        }
        login.enterOtp(otp);
        login.waitUntilLoggedIn();

        Assert.assertTrue(driver.getTitle().contains("Tatva Connect"));

        new BookingPage(driver)
                .enterRouteFromConfig()
                .verifyGoodsOptions()
                .selectMaterialsAndGetVehicles()
                .selectRecommendedVehicleAndContinue();
    }

}
