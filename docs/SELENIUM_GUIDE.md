# Guía Completa de Selenium WebDriver

## ¿Qué es Selenium?

**Selenium** es un conjunto de herramientas de código abierto diseñado para automatizar navegadores web. Es ampliamente utilizado para testing de aplicaciones web, pero también puede ser usado para automatización de tareas repetitivas en navegadores.

## 🔧 Componentes de Selenium

### 1. Selenium WebDriver
- **Propósito**: API para controlar navegadores web
- **Lenguajes soportados**: Java, Python, C#, JavaScript, Ruby
- **Navegadores**: Chrome, Firefox, Safari, Edge, Internet Explorer

### 2. Selenium Grid
- **Propósito**: Ejecutar tests en paralelo en múltiples máquinas
- **Beneficios**: Escalabilidad y reducción de tiempo de ejecución

### 3. Selenium IDE
- **Propósito**: Herramienta de grabación y reproducción
- **Uso**: Prototipado rápido de tests

## 🚀 Selenium WebDriver en Detalle

### Arquitectura

```
Test Script (Java) → WebDriver API → Browser Driver → Browser
```

1. **Test Script**: Código de prueba escrito en Java
2. **WebDriver API**: Interfaz estándar de Selenium
3. **Browser Driver**: ChromeDriver, GeckoDriver, etc.
4. **Browser**: Chrome, Firefox, Safari, etc.

### Ventajas de Selenium WebDriver

✅ **Multiplataforma**: Windows, macOS, Linux  
✅ **Multi-navegador**: Chrome, Firefox, Safari, Edge  
✅ **Multi-lenguaje**: Java, Python, C#, JavaScript  
✅ **Código abierto**: Gratuito y con gran comunidad  
✅ **Flexible**: Integración con frameworks de testing  
✅ **Estable**: Ampliamente adoptado en la industria  

### Desventajas de Selenium WebDriver

❌ **Solo web**: No soporta aplicaciones de escritorio  
❌ **No genera reportes**: Necesita herramientas adicionales  
❌ **Curva de aprendizaje**: Requiere conocimientos de programación  
❌ **Mantenimiento**: Los tests pueden ser frágiles  

## 📚 Conceptos Fundamentales

### 1. Localizadores (Locators)

Los localizadores son estrategias para encontrar elementos en una página web:

```java
// Por ID (más confiable)
driver.findElement(By.id("username"));

// Por nombre
driver.findElement(By.name("password"));

// Por clase CSS
driver.findElement(By.className("btn-primary"));

// Por selector CSS
driver.findElement(By.cssSelector("#login-button"));

// Por XPath
driver.findElement(By.xpath("//button[@id='login-button']"));

// Por texto del enlace
driver.findElement(By.linkText("Iniciar Sesión"));

// Por texto parcial del enlace
driver.findElement(By.partialLinkText("Iniciar"));

// Por nombre de etiqueta
driver.findElement(By.tagName("button"));
```

### 2. Acciones Básicas

```java
// Hacer clic
element.click();

// Escribir texto
element.sendKeys("texto");

// Limpiar campo
element.clear();

// Obtener texto
String texto = element.getText();

// Obtener atributo
String valor = element.getAttribute("value");

// Verificar si está habilitado
boolean habilitado = element.isEnabled();

// Verificar si está visible
boolean visible = element.isDisplayed();
```

### 3. Navegación

```java
// Navegar a URL
driver.get("https://ejemplo.com");

// Navegar hacia atrás
driver.navigate().back();

// Navegar hacia adelante
driver.navigate().forward();

// Recargar página
driver.navigate().refresh();

// Obtener título actual
String titulo = driver.getTitle();

// Obtener URL actual
String url = driver.getCurrentUrl();
```

### 4. Gestión de Ventanas

```java
// Cambiar a ventana por handle
driver.switchTo().window(windowHandle);

// Obtener handle de ventana actual
String currentWindow = driver.getWindowHandle();

// Obtener todos los handles
Set<String> allWindows = driver.getWindowHandles();

// Cambiar a frame
driver.switchTo().frame("frameName");

// Volver al contenido principal
driver.switchTo().defaultContent();
```

## ⏱️ Estrategias de Espera

### 1. Espera Implícita
```java
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
```
- **Uso**: Espera global para todos los elementos
- **Problema**: Puede hacer tests más lentos

### 2. Espera Explícita (Recomendada)
```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement element = wait.until(
    ExpectedConditions.visibilityOfElementLocated(By.id("elemento"))
);
```
- **Uso**: Espera específica para condiciones particulares
- **Ventaja**: Mayor control y precisión

### 3. Condiciones de Espera Comunes
```java
// Elemento visible
ExpectedConditions.visibilityOfElementLocated(By.id("elemento"));

// Elemento clickeable
ExpectedConditions.elementToBeClickable(By.id("boton"));

// Presencia del elemento en DOM
ExpectedConditions.presenceOfElementLocated(By.id("elemento"));

// Texto específico en elemento
ExpectedConditions.textToBe(By.id("elemento"), "Texto esperado");

// URL contiene texto
ExpectedConditions.urlContains("dashboard");
```

## 🎯 Buenas Prácticas

### 1. Prioridad de Localizadores
1. **ID**: Más único y estable
2. **Name**: Buena opción si es único
3. **CSS Selector**: Flexible y rápido
4. **XPath**: Poderoso pero puede ser frágil

### 2. Estructura de Tests
```java
@BeforeEach
void setUp() {
    // Configuración inicial
}

@Test
void nombreDescriptivoDelTest() {
    // Arrange - Preparar
    // Act - Ejecutar
    // Assert - Verificar
}

@AfterEach
void tearDown() {
    // Limpieza de recursos
}
```

### 3. Principios SOLID en Testing
- **Responsabilidad única**: Un test, una funcionalidad
- **DRY (Don't Repeat Yourself)**: Reutilizar código común
- **Nombres descriptivos**: Tests autoexplicativos
- **Tests independientes**: No depender de orden de ejecución

### 4. Gestión de Datos de Prueba
```java
// Constantes para datos de test
public static final String VALID_USERNAME = "standard_user";
public static final String VALID_PASSWORD = "secret_sauce";
public static final String BASE_URL = "https://www.saucedemo.com/";
```

## 🔧 Configuraciones Avanzadas

### 1. Opciones de Chrome
```java
ChromeOptions options = new ChromeOptions();
options.addArguments("--headless"); // Modo sin interfaz gráfica
options.addArguments("--disable-gpu");
options.addArguments("--window-size=1920,1080");
WebDriver driver = new ChromeDriver(options);
```

### 2. Configuración de Timeouts
```java
driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
```

### 3. Capturas de Pantalla
```java
TakesScreenshot screenshot = (TakesScreenshot) driver;
File sourceFile = screenshot.getScreenshotAs(OutputType.FILE);
FileUtils.copyFile(sourceFile, new File("screenshot.png"));
```

## 📊 Integración con Frameworks de Testing

### JUnit 5
```java
@ExtendWith(SeleniumExtension.class)
class MiTest {
    
    @Test
    @DisplayName("Debería hacer login exitosamente")
    void deberiaHacerLoginExitosamente() {
        // Test implementation
    }
}
```

### TestNG
```java
@Test(groups = "smoke")
public void loginTest() {
    // Test implementation
}
```

## 🚨 Problemas Comunes y Soluciones

### 1. ElementNotFound
```java
// Problema: Elemento no encontrado
// Solución: Usar esperas explícitas
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.presenceOfElementLocated(By.id("elemento")));
```

### 2. StaleElementReference
```java
// Problema: Elemento ya no está en el DOM
// Solución: Re-localizar el elemento
WebElement element = driver.findElement(By.id("elemento"));
// ... página se recarga ...
element = driver.findElement(By.id("elemento")); // Re-localizar
```

### 3. Tests Lentos
```java
// Problema: Tests muy lentos
// Solución: Usar esperas explícitas en lugar de implícitas
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
```

## 📈 Métricas y Reporting

### 1. Tiempo de Ejecución
```java
long startTime = System.currentTimeMillis();
// ... ejecutar test ...
long endTime = System.currentTimeMillis();
System.out.println("Tiempo: " + (endTime - startTime) + "ms");
```

### 2. Integración con Allure
```java
@Test
@Description("Test de login con credenciales válidas")
@Severity(SeverityLevel.CRITICAL)
void loginExitoso() {
    // Test implementation
}
```

## 🌐 Recursos Adicionales

- **Documentación Oficial**: [selenium.dev](https://selenium.dev)
- **Selenium Grid**: Para ejecución en paralelo
- **Docker Selenium**: Para entornos containerizados
- **Sauce Labs / BrowserStack**: Para testing en la nube
- **Playwright**: Alternativa moderna a Selenium

---

Esta guía proporciona una base sólida para entender y utilizar Selenium WebDriver efectivamente en proyectos de testing automatizado.