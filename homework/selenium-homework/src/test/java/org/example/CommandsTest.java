package org.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public class CommandsTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        // Setup Chrome driver using WebDriverManager
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // optional: start maximized
        options.addArguments("start-maximized");
        driver = new ChromeDriver(options);

        // Explicit wait
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Commands test: dynamic controls and drag & drop checks")
    public void commandsTest() {
        // 1. Open the Chrome browser. (done in setUp)

        // 2. Navigate to dynamic controls page.
        driver.get("http://the-internet.herokuapp.com/dynamic_controls");

        // Locators for input, button and message inside the input-example section
        By inputLocator = By.cssSelector("#input-example input");
        By buttonLocator = By.cssSelector("#input-example button");
        By messageLocator = By.id("message");

        // 3. Click the "Enable" button.
        wait.until(ExpectedConditions.elementToBeClickable(buttonLocator)).click();

        // 4. Check that the input field is enabled and that the text "It's enabled!" is visible.
        // Wait for the input to become enabled (elementToBeClickable ensures enabled + visible)
        WebElement inputElement = wait.until(ExpectedConditions.elementToBeClickable(inputLocator));
        boolean inputEnabled = inputElement.isEnabled();

        // Wait for message text to be exactly "It's enabled!"
        boolean messageVisible = wait.until(ExpectedConditions.textToBe(messageLocator, "It's enabled!"));

        if (inputEnabled && messageVisible) {
            System.out.println("Input field enabled and text visible");
        } else {
            System.out.println("Input field NOT enabled or message not visible as expected");
            Assertions.fail("Input field not enabled or message not visible");
        }

        // 5. Check that the button text has changed from "Enable" to "Disable".
        // Wait for the button to exist and get its text.
        WebElement button = wait.until(ExpectedConditions.visibilityOfElementLocated(buttonLocator));
        String buttonText = button.getText().trim();

        if ("Disable".equalsIgnoreCase(buttonText)) {
            System.out.println("Button text changed successfully");
        } else {
            System.out.println("Button text did NOT change to 'Disable' (actual: '" + buttonText + "')");
            Assertions.fail("Button text did not change to 'Disable'");
        }

        // 6. Enter "Bootcamp" in the input field and then clear it.
        inputElement.clear();
        inputElement.sendKeys("Bootcamp");
        // Verify text present
        String currentValue = inputElement.getAttribute("value");
        Assertions.assertEquals("Bootcamp", currentValue, "Input value should be 'Bootcamp' after typing.");
        // Now clear it
        inputElement.clear();
        String clearedValue = inputElement.getAttribute("value");
        Assertions.assertTrue(clearedValue == null || clearedValue.isEmpty(), "Input should be cleared.");

        // 7. Navigate to drag_and_drop page.
        driver.get("http://the-internet.herokuapp.com/drag_and_drop");

        // 8. Check that columns A and B have the same Y coordinate.
        By columnALocator = By.id("column-a");
        By columnBLocator = By.id("column-b");

        WebElement columnA = wait.until(ExpectedConditions.visibilityOfElementLocated(columnALocator));
        WebElement columnB = wait.until(ExpectedConditions.visibilityOfElementLocated(columnBLocator));

        int yA = columnA.getLocation().getY();
        int yB = columnB.getLocation().getY();

        if (yA == yB) {
            System.out.println("Columns A and B aligned successfully");
        } else {
            System.out.println("Columns A and B NOT aligned. yA=" + yA + ", yB=" + yB);
            Assertions.fail("Columns A and B Y coordinates differ");
        }
    }
}
