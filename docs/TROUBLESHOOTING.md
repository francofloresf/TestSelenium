# Configuración y Troubleshooting de Selenium

## 🔧 Configuración del Entorno

### Prerrequisitos del Sistema

#### Java Development Kit (JDK)
```bash
# Verificar versión de Java
java -version
javac -version

# Versión recomendada: JDK 11 o superior
```

#### Maven
```bash
# Verificar instalación de Maven
mvn -version

# Descargar desde: https://maven.apache.org/download.cgi
```

#### Navegadores Web
- **Google Chrome**: Versión más reciente
- **Mozilla Firefox**: Versión más reciente
- **Microsoft Edge**: Versión más reciente

### Configuración de IDE

#### IntelliJ IDEA
1. **Instalar plugins necesarios**:
   - Selenium UI Testing
   - Maven Helper
   - JUnit

2. **Configurar JDK**:
   ```
   File → Project Structure → Project → Project SDK
   ```

3. **Importar proyecto Maven**:
   ```
   File → Open → Seleccionar pom.xml
   ```

#### VS Code
1. **Extensiones recomendadas**:
   - Extension Pack for Java
   - Test Runner for Java
   - Maven for Java

2. **Configuración de workspace**:
   ```json
   {
     "java.configuration.updateBuildConfiguration": "automatic",
     "java.test.defaultConfig": "junit-jupiter"
   }
   ```

## 🚨 Problemas Comunes y Soluciones

### 1. WebDriver Issues

#### Error: "ChromeDriver not found"
```java
// ❌ Problema: Driver no encontrado
WebDriver driver = new ChromeDriver();

// ✅ Solución 1: Usar WebDriverManager
WebDriverManager.chromedriver().setup();
WebDriver driver = new ChromeDriver();

// ✅ Solución 2: Usar Selenium Manager (Selenium 4+)
// Ya incluido automáticamente, solo necesitas:
WebDriver driver = new ChromeDriver();
```

#### Error: "Session not created: version mismatch"
```bash
# Problema: Versión del driver incompatible con el navegador

# Solución 1: Actualizar Chrome
# Ir a chrome://settings/help

# Solución 2: Usar WebDriverManager
<dependency>
    <groupId>io.github.bonigarcia</groupId>
    <artifactId>webdrivermanager</artifactId>
    <version>5.6.2</version>
</dependency>
```

#### Configuración para diferentes navegadores:
```java
public class DriverFactory {
    public static WebDriver createDriver(String browserName) {
        switch (browserName.toLowerCase()) {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                return new ChromeDriver(chromeOptions);
                
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--disable-blink-features=AutomationControlled");
                return new FirefoxDriver(firefoxOptions);
                
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--disable-blink-features=AutomationControlled");
                return new EdgeDriver(edgeOptions);
                
            default:
                throw new IllegalArgumentException("Browser not supported: " + browserName);
        }
    }
}
```

### 2. Element Location Issues

#### Error: "NoSuchElementException"
```java
// ❌ Problema: Elemento no encontrado inmediatamente
driver.findElement(By.id("dynamic-element")).click();

// ✅ Solución: Usar esperas explícitas
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement element = wait.until(
    ExpectedConditions.presenceOfElementLocated(By.id("dynamic-element"))
);
element.click();
```

#### Error: "ElementNotInteractableException"
```java
// ❌ Problema: Elemento no es clickeable
driver.findElement(By.id("button")).click();

// ✅ Solución: Esperar que sea clickeable
WebElement button = wait.until(
    ExpectedConditions.elementToBeClickable(By.id("button"))
);
button.click();
```

#### Error: "StaleElementReferenceException"
```java
// ❌ Problema: Elemento ya no está en el DOM
WebElement element = driver.findElement(By.id("dynamic-content"));
// ... página se recarga ...
element.click(); // Error aquí

// ✅ Solución: Re-localizar el elemento
WebElement element = driver.findElement(By.id("dynamic-content"));
// ... página se recarga ...
element = driver.findElement(By.id("dynamic-content")); // Re-localizar
element.click();
```

### 3. Timing Issues

#### Tests intermitentes por problemas de timing:
```java
public class RobustWaits {
    private WebDriverWait wait;
    
    public RobustWaits(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    
    // Esperar que la página cargue completamente
    public void waitForPageLoad() {
        wait.until(driver -> 
            ((JavascriptExecutor) driver)
                .executeScript("return document.readyState")
                .equals("complete"));
    }
    
    // Esperar que jQuery termine (si aplica)
    public void waitForJQuery() {
        wait.until(driver -> 
            (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return jQuery.active == 0"));
    }
    
    // Esperar que un elemento sea visible Y clickeable
    public WebElement waitForElementReady(By locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }
}
```

### 4. Browser Configuration Issues

#### Configuración para modo headless:
```java
public class HeadlessConfig {
    public static WebDriver createHeadlessChrome() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        return new ChromeDriver(options);
    }
}
```

#### Configuración para CI/CD:
```java
public class CIConfig {
    public static WebDriver createCIDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-gpu");
        options.addArguments("--remote-debugging-port=9222");
        return new ChromeDriver(options);
    }
}
```

## 🔍 Debugging y Diagnóstico

### 1. Captura de Screenshots en fallos:
```java
public class DebugHelper {
    public static void captureFailureEvidence(WebDriver driver, String testName) {
        // Screenshot
        TakesScreenshot screenshot = (TakesScreenshot) driver;
        File sourceFile = screenshot.getScreenshotAs(OutputType.FILE);
        
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            File destFile = new File("target/failure-evidence/" + testName + "_" + timestamp + ".png");
            FileUtils.copyFile(sourceFile, destFile);
            
            // Page source
            String pageSource = driver.getPageSource();
            Files.write(Paths.get("target/failure-evidence/" + testName + "_" + timestamp + ".html"), 
                       pageSource.getBytes());
            
            // Console logs (Chrome)
            if (driver instanceof ChromeDriver) {
                LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
                StringBuilder logContent = new StringBuilder();
                for (LogEntry entry : logs) {
                    logContent.append(entry.toString()).append("\n");
                }
                Files.write(Paths.get("target/failure-evidence/" + testName + "_" + timestamp + ".log"), 
                           logContent.toString().getBytes());
            }
            
        } catch (IOException e) {
            System.err.println("Failed to capture failure evidence: " + e.getMessage());
        }
    }
}
```

### 2. Logging detallado:
```java
// logback.xml en src/test/resources
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <logger name="org.openqa.selenium" level="INFO"/>
    <logger name="io.github.bonigarcia" level="INFO"/>
    
    <root level="INFO">
        <appender-ref ref="STDOUT"/>
    </root>
</configuration>
```

### 3. Elemento highlighting para debugging:
```java
public class ElementHighlighter {
    private WebDriver driver;
    
    public ElementHighlighter(WebDriver driver) {
        this.driver = driver;
    }
    
    public void highlight(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        
        // Guardar estilo original
        String originalStyle = element.getAttribute("style");
        
        // Aplicar highlight
        js.executeScript(
            "arguments[0].setAttribute('style', 'border: 3px solid red; background-color: yellow;');", 
            element
        );
        
        try {
            Thread.sleep(1000); // Pausa para visualizar
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Restaurar estilo original
        js.executeScript(
            "arguments[0].setAttribute('style', arguments[1]);", 
            element, originalStyle
        );
    }
}
```

## ⚡ Optimización de Performance

### 1. Reutilización de WebDriver:
```java
public class DriverManager {
    private static WebDriver driver;
    
    public static WebDriver getDriver() {
        if (driver == null) {
            driver = createDriver();
        }
        return driver;
    }
    
    private static WebDriver createDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-images"); // Cargar más rápido
        options.addArguments("--disable-javascript"); // Si no es necesario
        return new ChromeDriver(options);
    }
    
    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
```

### 2. Paralelización de tests:
```xml
<!-- En pom.xml para Maven Surefire -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.0.0-M7</version>
    <configuration>
        <parallel>methods</parallel>
        <threadCount>3</threadCount>
        <perCoreThreadCount>true</perCoreThreadCount>
    </configuration>
</plugin>
```

### 3. TestNG para paralelización:
```java
// testng.xml
<?xml version="1.0" encoding="UTF-8"?>
<suite name="ParallelTests" parallel="methods" thread-count="3">
    <test name="LoginTests">
        <classes>
            <class name="com.ejemplo.tests.LoginTest"/>
        </classes>
    </test>
</suite>
```

## 🐳 Docker Configuration

### Dockerfile para tests:
```dockerfile
FROM selenoid/vnc:chrome_78.0
USER root

# Instalar Java
RUN apt-get update && apt-get install -y openjdk-11-jdk maven

# Copiar código fuente
COPY . /app
WORKDIR /app

# Ejecutar tests
CMD ["mvn", "test"]
```

### Docker Compose para Selenium Grid:
```yaml
version: '3'
services:
  selenium-hub:
    image: selenium/hub:4.15.0
    container_name: selenium-hub
    ports:
      - "4444:4444"

  chrome:
    image: selenium/node-chrome:4.15.0
    shm_size: 2gb
    depends_on:
      - selenium-hub
    environment:
      - HUB_HOST=selenium-hub
      - HUB_PORT=4444
```

## 📊 Monitoring y Reportes

### 1. Allure Reports:
```xml
<dependency>
    <groupId>io.qameta.allure</groupId>
    <artifactId>allure-junit5</artifactId>
    <version>2.24.0</version>
    <scope>test</scope>
</dependency>
```

```java
@Test
@Description("Verificar login exitoso")
@Severity(SeverityLevel.CRITICAL)
@Story("Autenticación de usuario")
void loginExitoso() {
    // Test implementation
}
```

### 2. ExtentReports:
```java
public class ExtentManager {
    private static ExtentReports extent;
    private static ExtentTest test;
    
    public static void initReports() {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }
    
    public static ExtentTest createTest(String testName) {
        test = extent.createTest(testName);
        return test;
    }
    
    public static void flushReports() {
        extent.flush();
    }
}
```

## 🔐 Mejores Prácticas de Seguridad

### 1. Gestión de credenciales:
```java
// Usar variables de entorno
String username = System.getenv("TEST_USERNAME");
String password = System.getenv("TEST_PASSWORD");

// O archivos de propiedades encriptados
Properties props = new Properties();
props.load(new FileInputStream("credentials.properties"));
```

### 2. Evitar hardcoding de datos sensibles:
```java
// ❌ Evitar
String apiKey = "sk-1234567890abcdef";

// ✅ Mejor
String apiKey = ConfigReader.getProperty("api.key");
```

Esta guía de troubleshooting te ayudará a resolver los problemas más comunes y optimizar tu configuración de Selenium.