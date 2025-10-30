# Manual de Mejores Prácticas para Testing con Selenium

## 🎯 Principios Fundamentales

### 1. **Principio DRY (Don't Repeat Yourself)**
Evita duplicar código creando métodos reutilizables:

```java
// ❌ Repetitivo
@Test
void test1() {
    driver.get("https://example.com");
    driver.findElement(By.id("username")).sendKeys("user1");
    driver.findElement(By.id("password")).sendKeys("pass1");
    driver.findElement(By.id("login")).click();
}

@Test
void test2() {
    driver.get("https://example.com");
    driver.findElement(By.id("username")).sendKeys("user2");
    driver.findElement(By.id("password")).sendKeys("pass2");
    driver.findElement(By.id("login")).click();
}

// ✅ Reutilizable
private void login(String username, String password) {
    driver.get("https://example.com");
    driver.findElement(By.id("username")).sendKeys(username);
    driver.findElement(By.id("password")).sendKeys(password);
    driver.findElement(By.id("login")).click();
}
```

### 2. **Principio SOLID en Testing**

#### Single Responsibility Principle
```java
// ❌ Múltiples responsabilidades
@Test
void testCompleto() {
    // Login
    // Crear producto
    // Verificar inventario
    // Logout
}

// ✅ Responsabilidad única
@Test
void deberiaPermitirLoginExitoso() {
    // Solo login
}

@Test
void deberiaCrearProductoCorrectamente() {
    // Solo creación de producto
}
```

## 🏗️ Page Object Model (POM)

### ¿Qué es Page Object Model?

Es un patrón de diseño que crea una capa de abstracción entre los tests y la interfaz de usuario, encapsulando los elementos y acciones de cada página en clases separadas.

### Implementación Básica

#### 1. Clase Base para Pages
```java
public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    protected void clickElement(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }
    
    protected void typeText(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }
    
    protected String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }
}
```

#### 2. Login Page Object
```java
public class LoginPage extends BasePage {
    // Localizadores
    private final By usernameField = By.id("user-name");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");
    
    public LoginPage(WebDriver driver) {
        super(driver);
    }
    
    // Acciones
    public LoginPage enterUsername(String username) {
        typeText(usernameField, username);
        return this;
    }
    
    public LoginPage enterPassword(String password) {
        typeText(passwordField, password);
        return this;
    }
    
    public ProductsPage clickLogin() {
        clickElement(loginButton);
        return new ProductsPage(driver);
    }
    
    public String getErrorMessage() {
        return getText(errorMessage);
    }
    
    // Método de conveniencia
    public ProductsPage login(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}
```

#### 3. Products Page Object
```java
public class ProductsPage extends BasePage {
    private final By pageTitle = By.cssSelector(".title");
    private final By inventoryItems = By.cssSelector(".inventory_item");
    
    public ProductsPage(WebDriver driver) {
        super(driver);
    }
    
    public String getPageTitle() {
        return getText(pageTitle);
    }
    
    public int getProductCount() {
        return driver.findElements(inventoryItems).size();
    }
    
    public boolean isDisplayed() {
        try {
            return getText(pageTitle).equals("Products");
        } catch (Exception e) {
            return false;
        }
    }
}
```

#### 4. Test Refactorizado con POM
```java
public class LoginTestWithPOM {
    private WebDriver driver;
    private LoginPage loginPage;
    
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.saucedemo.com/");
        loginPage = new LoginPage(driver);
    }
    
    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }
    
    @Test
    @DisplayName("Login exitoso debería mostrar página de productos")
    void loginExitoso_MuestraProductos() {
        ProductsPage productsPage = loginPage.login("standard_user", "secret_sauce");
        
        Assertions.assertTrue(productsPage.isDisplayed());
        Assertions.assertEquals("Products", productsPage.getPageTitle());
    }
    
    @Test
    @DisplayName("Login con credenciales inválidas debería mostrar error")
    void loginInvalido_MuestraError() {
        loginPage.login("invalid_user", "invalid_password");
        
        String errorMessage = loginPage.getErrorMessage();
        Assertions.assertTrue(errorMessage.contains("Epic sadface"));
    }
}
```

## 🔄 Fluent Interface Pattern

El patrón Fluent Interface permite encadenar métodos para crear código más legible:

```java
// Implementación en Page Object
public LoginPage enterCredentials(String username, String password) {
    enterUsername(username);
    enterPassword(password);
    return this;
}

// Uso fluido en tests
@Test
void testLoginFluido() {
    ProductsPage products = new LoginPage(driver)
        .enterUsername("standard_user")
        .enterPassword("secret_sauce")
        .clickLogin();
        
    Assertions.assertTrue(products.isDisplayed());
}
```

## 📊 Gestión de Datos de Prueba

### 1. Constantes en Clases Separadas
```java
public class TestData {
    // Usuarios
    public static final String STANDARD_USER = "standard_user";
    public static final String LOCKED_USER = "locked_out_user";
    public static final String PROBLEM_USER = "problem_user";
    
    // Passwords
    public static final String VALID_PASSWORD = "secret_sauce";
    public static final String INVALID_PASSWORD = "wrong_password";
    
    // URLs
    public static final String BASE_URL = "https://www.saucedemo.com/";
    
    // Mensajes esperados
    public static final String PRODUCTS_TITLE = "Products";
    public static final String LOGIN_ERROR = "Epic sadface";
}
```

### 2. Tests Parametrizados con JUnit 5
```java
@ParameterizedTest
@DisplayName("Login con diferentes usuarios válidos")
@ValueSource(strings = {"standard_user", "performance_glitch_user", "problem_user"})
void loginConUsuariosValidos(String username) {
    ProductsPage products = loginPage.login(username, TestData.VALID_PASSWORD);
    Assertions.assertTrue(products.isDisplayed());
}

@ParameterizedTest
@DisplayName("Login con credenciales inválidas")
@CsvSource({
    "invalid_user, secret_sauce",
    "standard_user, wrong_password",
    "'', secret_sauce",
    "standard_user, ''"
})
void loginConCredencialesInvalidas(String username, String password) {
    loginPage.login(username, password);
    String error = loginPage.getErrorMessage();
    Assertions.assertTrue(error.contains("Epic sadface"));
}
```

### 3. Uso de Archivos de Configuración
```java
// config.properties
base.url=https://www.saucedemo.com/
browser=chrome
timeout=10
headless=false

// ConfigReader.java
public class ConfigReader {
    private static Properties properties;
    
    static {
        try {
            properties = new Properties();
            FileInputStream file = new FileInputStream("src/test/resources/config.properties");
            properties.load(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}
```

## 🎯 Estrategias de Espera Avanzadas

### 1. Esperas Personalizadas
```java
public class CustomWaits {
    private WebDriverWait wait;
    
    public CustomWaits(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    public void waitForPageToLoad() {
        wait.until(driver -> 
            ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete"));
    }
    
    public void waitForTextToChange(By locator, String initialText) {
        wait.until(driver -> !driver.findElement(locator).getText().equals(initialText));
    }
    
    public void waitForElementToBeRemoved(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }
}
```

### 2. Manejo de Elementos Dinámicos
```java
public void waitForAjaxToComplete() {
    wait.until(driver -> {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        return js.executeScript("return jQuery.active == 0");
    });
}

public void waitForSpinnerToDisappear() {
    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".spinner")));
}
```

## 🧪 Estructura de Tests Robusta

### 1. Base Test Class
```java
public abstract class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;
    
    @BeforeEach
    void setUp() {
        initializeDriver();
        navigateToApplication();
    }
    
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
    
    private void initializeDriver() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(ConfigReader.getProperty("headless"))) {
            options.addArguments("--headless");
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(
            Integer.parseInt(ConfigReader.getProperty("timeout"))));
    }
    
    private void navigateToApplication() {
        driver.get(ConfigReader.getProperty("base.url"));
    }
    
    protected void takeScreenshot(String testName) {
        TakesScreenshot screenshot = (TakesScreenshot) driver;
        File sourceFile = screenshot.getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(sourceFile, 
                new File("screenshots/" + testName + "_" + System.currentTimeMillis() + ".png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

### 2. Test Classes Específicas
```java
@DisplayName("Tests de Autenticación")
class AuthenticationTests extends BaseTest {
    
    private LoginPage loginPage;
    
    @BeforeEach
    void setUpAuth() {
        loginPage = new LoginPage(driver);
    }
    
    @Test
    @DisplayName("Login exitoso con usuario estándar")
    @Tag("smoke")
    void shouldLoginSuccessfullyWithStandardUser() {
        ProductsPage products = loginPage.login(TestData.STANDARD_USER, TestData.VALID_PASSWORD);
        
        assertAll("Verificaciones de login exitoso",
            () -> assertTrue(products.isDisplayed(), "Página de productos debería estar visible"),
            () -> assertEquals(TestData.PRODUCTS_TITLE, products.getPageTitle(), "Título incorrecto")
        );
    }
    
    @Test
    @DisplayName("Login fallido debería mostrar mensaje de error")
    @Tag("negative")
    void shouldShowErrorMessageForInvalidCredentials() {
        loginPage.login("invalid_user", "invalid_password");
        
        String errorMessage = loginPage.getErrorMessage();
        assertTrue(errorMessage.contains(TestData.LOGIN_ERROR), 
            "Mensaje de error no encontrado: " + errorMessage);
    }
}
```

## 📋 Test Suites y Organización

### 1. Uso de Tags para Categorización
```java
@Tag("smoke")      // Tests críticos
@Tag("regression") // Tests de regresión
@Tag("negative")   // Tests de casos negativos
@Tag("slow")       // Tests que tardan más tiempo
```

### 2. Configuración de Suites en JUnit 5
```java
@SelectClasses({
    AuthenticationTests.class,
    ProductTests.class,
    CheckoutTests.class
})
@SelectPackages("com.ejemplo.tests")
@IncludeTags("smoke")
class SmokeTestSuite {
}
```

## 🔧 Herramientas y Utilerías

### 1. Element Helper
```java
public class ElementHelper {
    private WebDriver driver;
    private WebDriverWait wait;
    
    public ElementHelper(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    public void scrollToElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }
    
    public void highlightElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].style.border='3px solid red'", element);
    }
    
    public boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }
}
```

### 2. Screenshot Helper
```java
public class ScreenshotHelper {
    public static void captureScreenshot(WebDriver driver, String fileName) {
        TakesScreenshot screenshot = (TakesScreenshot) driver;
        File sourceFile = screenshot.getScreenshotAs(OutputType.FILE);
        File destFile = new File("target/screenshots/" + fileName + ".png");
        
        try {
            FileUtils.copyFile(sourceFile, destFile);
            System.out.println("Screenshot captured: " + destFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }
    }
}
```

## 📊 Reporting y Métricas

### 1. TestWatcher para Captura Automática
```java
public class TestWatcher implements org.junit.jupiter.api.extension.TestWatcher {
    
    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String testName = context.getDisplayName();
        WebDriver driver = getDriverFromContext(context);
        if (driver != null) {
            ScreenshotHelper.captureScreenshot(driver, "FAILED_" + testName);
        }
    }
    
    @Override
    public void testSuccessful(ExtensionContext context) {
        System.out.println("✅ Test passed: " + context.getDisplayName());
    }
}

// Uso en test class
@ExtendWith(TestWatcher.class)
class MyTests extends BaseTest {
    // Tests aquí
}
```

Esta guía de mejores prácticas te ayudará a crear tests más robustos, mantenibles y escalables con Selenium WebDriver.