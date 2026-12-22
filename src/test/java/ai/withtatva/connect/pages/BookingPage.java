package ai.withtatva.connect.pages;

import ai.withtatva.connect.base.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.Arrays;
import java.util.List;

/** Page object for the intracity goods booking route and load screen. */
public class BookingPage extends BasePage {
    private final By pickupAddress = By.cssSelector("input[placeholder='Search pickup address']");
    private final By dropAddress = By.cssSelector("input[placeholder='Search drop address']");
    private final By addressSuggestion = By.cssSelector(".pac-container .pac-item:first-child");
    private final By continueButton = By.xpath("//button[normalize-space()='Continue']");
    private final By goodsHeading = By.xpath("//h2[normalize-space()='What are you sending?']");
    private final By selectedGoodsType = By.xpath("//button[contains(normalize-space(.),'Send goods')]");
    private final By cement = By.xpath("//button[normalize-space()='Cement']");
    private final By sand = By.xpath("//button[normalize-space()='Sand']");
    private final By bricks = By.xpath("//button[normalize-space()='Bricks']");
    private final By steel = By.xpath("//button[normalize-space()='Steel']");
    private final By plywood = By.xpath("//button[normalize-space()='Plywood']");
    private final By tiles = By.xpath("//button[normalize-space()='Tiles']");
    private final By customItem = By.xpath("//button[normalize-space()='Custom item']");
    private final By selectedLoad = By.xpath("//h3[starts-with(normalize-space(.),'Your load')]");
    private final By getVehiclesSlider = By.cssSelector("[aria-label='Get vehicles']");
    private final By recommendedBadge = By.xpath("//*[normalize-space()='Recommended']");
    private final By recommendedVehicleCard = By.xpath(
            "//*[normalize-space()='Recommended']/ancestor::button[1]"
                    + " | //*[normalize-space()='Recommended']/ancestor::*[@role='button'][1]"
                    + " | //*[normalize-space()='Recommended']/ancestor::div[contains(@class,'cursor-pointer')][1]");
    private final By slideToContinueSlider = By.xpath(
            "//*[normalize-space()='Slide to continue']/preceding-sibling::*[1]"
                    + " | //*[normalize-space()='Slide to continue']/ancestor::*"
                    + "[self::button or @role='button' or @role='slider'][1]");

    public BookingPage(WebDriver driver) {
        super(driver);
    }

    public BookingPage enterRouteFromConfig() {
        enterAddress(pickupAddress, required("test.pickup.address"));
        enterAddress(dropAddress, required("test.drop.address"));
        click(continueButton);
        visible(goodsHeading);
        return this;
    }

    public BookingPage verifyGoodsOptions() {
        visible(selectedGoodsType);
        visible(cement);
        visible(sand);
        visible(bricks);
        visible(steel);
        visible(plywood);
        visible(tiles);
        visible(customItem);
        return this;
    }

    /** Selects the configured materials and slides the vehicle handle completely to the right. */
    public BookingPage selectMaterialsAndGetVehicles() {
        String configuredMaterials = Config.get("test.materials");
        if (configuredMaterials == null || configuredMaterials.isBlank()) {
            configuredMaterials = "Cement,Bricks,Steel,Plywood,Tiles";
        }
        List<String> materials = Arrays.stream(configuredMaterials.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();

        for (String material : materials) {
            By materialButton = By.xpath("//button[normalize-space()=" + xpathLiteral(material) + "]");
            WebElement button = visible(materialButton);
            if (!"true".equalsIgnoreCase(button.getAttribute("aria-pressed"))) {
                clickMaterialButton(materialButton);
            }
        }

        waitFor("timeout.seconds").until(d -> {
            String heading = d.findElement(selectedLoad).getText();
            return heading.replaceAll("\\s+", " ").contains("(" + materials.size() + ")");
        });

        slideVehicleHandleToRight();
        return this;
    }

    /** Selects the card marked Recommended and slides the booking confirmation control to the right. */
    public BookingPage selectRecommendedVehicleAndContinue() {
        WebElement badge = visible(recommendedBadge);
        List<WebElement> cards = driver.findElements(recommendedVehicleCard);
        WebElement vehicleCard = cards.isEmpty() ? badge : cards.get(0);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", vehicleCard);
        if (!isSelected(vehicleCard)) {
            try {
                vehicleCard.click();
            } catch (ElementClickInterceptedException intercepted) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", vehicleCard);
            }
            waitFor("timeout.seconds").until(d -> {
                List<WebElement> current = d.findElements(recommendedVehicleCard);
                return current.isEmpty() || selectionConfirmed(current.get(0));
            });
        }

        slideHandleToRight(slideToContinueSlider);
        return this;
    }

    private void clickMaterialButton(By locator) {
        WebElement button = visible(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", button);
        button = waitFor("timeout.seconds").until(ExpectedConditions.elementToBeClickable(locator));
        try {
            button.click();
        } catch (ElementClickInterceptedException intercepted) {
            // A sticky header can overlap the button during responsive scrolling.
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }
        waitFor("timeout.seconds").until(d ->
                "true".equalsIgnoreCase(d.findElement(locator).getAttribute("aria-pressed")));
    }

    private void slideVehicleHandleToRight() {
        slideHandleToRight(getVehiclesSlider);
    }

    private void slideHandleToRight(By handleLocator) {
        WebElement handle = visible(handleLocator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", handle);
        handle = visible(handleLocator);
        WebElement track = handle.findElement(By.xpath(".."));
        int distance = Math.max(1, track.getSize().getWidth() - handle.getSize().getWidth() - 10);

        Actions drag = new Actions(driver)
                .moveToElement(handle)
                .clickAndHold();
        int moved = 0;
        while (moved < distance) {
            int step = Math.min(16, distance - moved);
            drag.moveByOffset(step, 0);
            moved += step;
        }
        drag.release().perform();

        if (!sliderReachedEnd(handleLocator)) {
            // The application explicitly supports keyboard completion for the same slider.
            handle = visible(handleLocator);
            handle.sendKeys(Keys.END);
            handle.sendKeys(Keys.ARROW_RIGHT);
            handle.sendKeys(Keys.ENTER);
            handle.sendKeys(Keys.SPACE);
        } else if (!driver.findElements(handleLocator).isEmpty()) {
            // Releasing at the end positions the handle; Enter fires the application's continue action.
            visible(handleLocator).sendKeys(Keys.ENTER);
        }

        waitFor("timeout.seconds").until(d -> sliderReachedEnd(handleLocator));
    }

    private boolean sliderReachedEnd(By handleLocator) {
        if (driver.findElements(handleLocator).isEmpty()) return true;
        WebElement handle = driver.findElement(handleLocator);
        if (!handle.isDisplayed()) return true;

        WebElement track = handle.findElement(By.xpath(".."));
        int maxDistance = track.getSize().getWidth() - handle.getSize().getWidth() - 10;
        String value = handle.getAttribute("aria-valuenow");
        String max = handle.getAttribute("aria-valuemax");
        if (value != null && max != null) {
            try {
                if (Double.parseDouble(value) >= Double.parseDouble(max)) return true;
            } catch (NumberFormatException ignored) {
                // Fall through to the visual position check.
            }
        }

        String transform = handle.getAttribute("style");
        if (transform == null || !transform.contains("translateX")) {
            transform = (String) ((JavascriptExecutor) driver).executeScript(
                    "return getComputedStyle(arguments[0]).transform;", handle);
        }
        java.util.regex.Matcher match = java.util.regex.Pattern
                .compile("(?:translateX\\(|matrix\\([^,]+,\\s*[^,]+,\\s*[^,]+,\\s*[^,]+,\\s*)(-?[0-9.]+)")
                .matcher(transform == null ? "" : transform);
        return match.find() && Double.parseDouble(match.group(1)) >= Math.max(1, maxDistance - 4);
    }

    private boolean isSelected(WebElement element) {
        String pressed = element.getAttribute("aria-pressed");
        String selected = element.getAttribute("data-selected");
        return "true".equalsIgnoreCase(pressed) || "true".equalsIgnoreCase(selected);
    }

    private boolean selectionConfirmed(WebElement element) {
        return isSelected(element)
                || (element.getAttribute("aria-pressed") == null
                && element.getAttribute("data-selected") == null);
    }

    private String xpathLiteral(String value) {
        if (!value.contains("'")) return "'" + value + "'";
        return "concat('" + value.replace("'", "',\"'\",'") + "')";
    }

    private void enterAddress(By fieldLocator, String address) {
        WebElement field = visible(fieldLocator);
        field.click();
        field.clear();
        field.sendKeys(address);
        waitFor("timeout.seconds").until(d -> {
            String value = field.getAttribute("value");
            return value != null && value.contains(address.split(",")[0].trim());
        });
        try {
            waitFor("timeout.seconds").until(ExpectedConditions.elementToBeClickable(addressSuggestion)).click();
        } catch (RuntimeException ignored) {
            // Google autocomplete also supports selecting the first result by keyboard.
            field.sendKeys(Keys.ARROW_DOWN, Keys.ENTER);
        }
        waitFor("timeout.seconds").until(d -> {
            String value = field.getAttribute("value");
            return value != null && !value.isBlank();
        });
    }

    private String required(String key) {
        String value = Config.get(key);
        if (value == null || value.isBlank() || value.startsWith("replace-with-")) {
            throw new IllegalArgumentException("Missing configuration: " + key
                    + " (set " + key.replace('.', '_').toUpperCase() + ")");
        }
        return value;
    }
}
