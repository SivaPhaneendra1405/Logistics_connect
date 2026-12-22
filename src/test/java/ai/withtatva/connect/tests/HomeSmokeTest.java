package ai.withtatva.connect.tests;

import ai.withtatva.connect.base.BaseTest;
import ai.withtatva.connect.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomeSmokeTest extends BaseTest {

    @Test
    public void homePageLoads() {
        HomePage home = new HomePage(driver).waitUntilLoaded();
        Assert.assertTrue(driver.getTitle().contains("Tatva Connect"));
        Assert.assertTrue(home.hasBookNow());
    }

    @Test
    public void scheduleWithoutDateStaysOnHome() throws InterruptedException {
        HomePage home = new HomePage(driver).waitUntilLoaded();
        if (home.isScheduleEnabled()) {
            home.clickSchedule();
            Thread.sleep(2000); // proving nothing happens; no element to wait on
        }
        Assert.assertFalse(driver.getCurrentUrl().contains("/schedule"));
    }
}
