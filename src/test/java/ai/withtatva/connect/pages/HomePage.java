package ai.withtatva.connect.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {
    // Text locators: replace with data-testid once developers add them
    private final By loader = By.xpath("//*[contains(text(),'Loading Tatva Logistics')]");
    private final By bookNow = By.xpath("//button[starts-with(normalize-space(.),'Book now')]");
    private final By schedule = By.xpath("//button[contains(.,'Schedule a vehicle')]");

    public HomePage(WebDriver driver) { super(driver); }

    public HomePage waitUntilLoaded() {
        waitFor("first.load.seconds").until(ExpectedConditions.invisibilityOfElementLocated(loader));
        // The loader can disappear before React finishes hydrating the service cards.
        // Wait for the element used by the smoke test so page readiness is deterministic.
        waitFor("first.load.seconds").until(ExpectedConditions.visibilityOfElementLocated(bookNow));
        visible(schedule);
        return this;
    }

    public boolean hasBookNow() { return visible(bookNow).isDisplayed(); }

    public boolean isScheduleEnabled() { return visible(schedule).isEnabled(); }

    public void clickSchedule() { click(schedule); }
}
