package ai.withtatva.connect.pages;

import ai.withtatva.connect.base.Config;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

public class BasePage {
    protected final WebDriver driver;

    public BasePage(WebDriver driver) { this.driver = driver; }

    protected WebDriverWait waitFor(String key) {
        return new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(Config.get(key))));
    }

    protected WebElement visible(By by) {
        return waitFor("timeout.seconds").until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        waitFor("timeout.seconds").until(ExpectedConditions.elementToBeClickable(by)).click();
    }
}
