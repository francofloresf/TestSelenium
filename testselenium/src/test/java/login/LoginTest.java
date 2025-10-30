package login;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class LoginTest {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver(); // Selenium Manager resuelve el driver
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0)); // mejor 0 si usamos esperas explícitas
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    void loginExitoso_MuestraListadoProductos() {
        driver.get("https://www.saucedemo.com/");
        // Esperar que el campo user esté visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));

        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Verificar que aparece el título "Products"
        WebElement title = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".title"))
        );
        Assertions.assertEquals("Products", title.getText());
    }
}
