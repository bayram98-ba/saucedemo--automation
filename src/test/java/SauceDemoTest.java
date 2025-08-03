import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.util.List;
import java.util.Map;

public class SauceDemoTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // Test verileri
    private final String URL = "https://www.saucedemo.com/v1/";
    private final String USERNAME = "standard_user";
    private final String PASSWORD = "secret_sauce";
    private final String FIRSTNAME = "TEST";
    private final String LASTNAME = "TEST";
    private final String ZIPCODE = "12345";

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", Map.of(
                "profile.password_manager_leak_detection", false
        ));
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, 10);
        driver.manage().window().maximize();
    }

    @Test
    public void testOrderProcess() {
        driver.get(URL);
        driver.findElement(By.id("user-name")).sendKeys(USERNAME);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.cssSelector(".btn_action")).click();

        // 1.Access control
        Assert.assertTrue(driver.findElement(By.cssSelector(".product_label")).isDisplayed(), "Login failed!");

        // 2. Add the first 2 items to your cart
        List<WebElement> products = driver.findElements(By.cssSelector(".btn_primary.btn_inventory"));
        products.get(0).click();
        products.get(1).click();

        // 3.Check your cart (2 products must be added)
        String NumberofItemsInTheCart = driver.findElement(By.cssSelector(".shopping_cart_badge")).getText();
        Assert.assertEquals(NumberofItemsInTheCart, "2", "The number of items in the cart is incorrect!");

        // 3. Go to cart page
        driver.findElement(By.cssSelector(".shopping_cart_link")).click();
        Assert.assertTrue(driver.findElement(By.cssSelector(".cart_list")).isDisplayed(), "Cart page could not be loaded!");

        // 4. Proceed to payment and fill out the information
        driver.findElement(By.cssSelector(".checkout_button")).click();
        driver.findElement(By.id("first-name")).sendKeys(FIRSTNAME);
        driver.findElement(By.id("last-name")).sendKeys(LASTNAME);
        driver.findElement(By.id("postal-code")).sendKeys(ZIPCODE);
        driver.findElement(By.cssSelector(".cart_button")).click();

        // 5. Complete the order
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".summary_total_label")));
        driver.findElement(By.cssSelector(".cart_button")).click();

        // 6. Check your thank you message
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".complete-header")));
        String ThankYouMessage = driver.findElement(By.cssSelector(".complete-header")).getText();
        Assert.assertEquals(ThankYouMessage, "THANK YOU FOR YOUR ORDER", "The order confirmation message is incorrect!");
    }

    @AfterClass
    public void kapat() {
        // Close the browser
        if (driver != null) {
            driver.quit();
        }
    }
}
