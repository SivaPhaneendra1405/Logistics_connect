package ai.withtatva.connect.base;

import java.nio.file.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.testng.ITestResult;
import org.testng.annotations.*;

public class BaseTest {
    protected WebDriver driver;

    @BeforeMethod
    public void start() {
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--window-size=1280,900");
        o.addArguments("--disable-gpu");
        // UI tests intentionally run with a visible browser. Do not add a headless argument here.
        driver = new ChromeDriver(o); // Selenium Manager fetches the driver
        driver.get(Config.get("base.url"));
    }

    @AfterMethod(alwaysRun = true)
    public void stop(ITestResult r) throws Exception {
        if (driver == null) return;
        try {
            if (r.getStatus() == ITestResult.FAILURE && driver instanceof TakesScreenshot) {
                Path dir = Files.createDirectories(Path.of("target", "screenshots"));
                try {
                    Files.write(dir.resolve(r.getName() + ".png"),
                            ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
                } catch (WebDriverException ignored) {
                    // Preserve the original test failure if Chrome has already disconnected.
                }
            }
        } finally {
            driver.quit();
        }
    }
}
