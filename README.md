# Proyecto de Testing con Selenium WebDriver

## Descripción del Proyecto

Este proyecto implementa pruebas automatizadas de interfaz de usuario utilizando **Selenium WebDriver** con **JUnit 5** para validar la funcionalidad de login en la aplicación web SauceDemo.

## 🎯 Objetivos

- Demostrar el uso de Selenium WebDriver para automatización de pruebas
- Implementar pruebas de login funcionales
- Aplicar buenas prácticas en testing automatizado
- Utilizar patrones de espera explícita para mayor estabilidad

## 🛠️ Tecnologías Utilizadas

- **Java 11+**: Lenguaje de programación principal
- **Maven**: Gestión de dependencias y construcción del proyecto
- **Selenium WebDriver 4.15.0**: Framework de automatización web
- **JUnit 5**: Framework de testing para Java
- **Chrome WebDriver**: Driver para navegador Chrome

## 📁 Estructura del Proyecto

```
testselenium/
├── pom.xml                     # Configuración Maven y dependencias
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/example/    # Código fuente principal
│   └── test/
│       └── java/
│           └── login/
│               └── LoginTest.java  # Tests de login
└── target/                     # Archivos compilados
```

## 🚀 Configuración del Entorno

### Prerrequisitos

1. **Java JDK 11 o superior**
2. **Maven 3.6+**
3. **Google Chrome** (última versión)
4. **IDE** (IntelliJ IDEA, Eclipse, VS Code)

### Instalación

1. Clonar o descargar el proyecto
2. Navegar al directorio del proyecto:
   ```bash
   cd testselenium
   ```
3. Compilar el proyecto:
   ```bash
   mvn clean compile
   ```
4. Ejecutar los tests:
   ```bash
   mvn test
   ```

## 📋 Casos de Prueba Implementados

### Test de Login Exitoso

**Archivo**: `src/test/java/login/LoginTest.java`

**Descripción**: Valida que un usuario puede iniciar sesión correctamente con credenciales válidas.

**Pasos del Test**:
1. Navegar a https://www.saucedemo.com/
2. Ingresar username: "standard_user"
3. Ingresar password: "secret_sauce"
4. Hacer clic en el botón de login
5. Verificar que se muestra la página de productos

**Resultado Esperado**: El usuario es redirigido a la página de productos con el título "Products"

## 🔧 Configuración de Selenium

### Gestión Automática de WebDriver

El proyecto utiliza **Selenium Manager** (incluido en Selenium 4+) que automáticamente:
- Descarga el driver de Chrome compatible
- Gestiona las versiones del driver
- Elimina la necesidad de configuración manual

### Estrategias de Espera

Se implementan **esperas explícitas** para mayor estabilidad:

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
```

### Configuración del WebDriver

```java
@BeforeEach
void setUp() {
    driver = new ChromeDriver();
    driver.manage().window().maximize();
    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
    wait = new WebDriverWait(driver, Duration.ofSeconds(10));
}
```

## 📊 Ejecución de Tests

### Desde la línea de comandos:
```bash
mvn test
```

### Desde el IDE:
- Hacer clic derecho en `LoginTest.java`
- Seleccionar "Run 'LoginTest'"

### Resultados:
Los tests se ejecutan en el navegador Chrome y muestran:
- ✅ Test exitoso: Login funcional
- 📊 Tiempo de ejecución
- 📝 Logs detallados

## 🎓 Conceptos de Testing Aplicados

### 1. **Arrange-Act-Assert (AAA)**
- **Arrange**: Configuración inicial (setUp)
- **Act**: Ejecución de acciones (login)
- **Assert**: Verificación de resultados (título "Products")

### 2. **Page Object Model (Preparado para implementar)**
- Separación de localizadores y acciones
- Mantenibilidad del código
- Reutilización de componentes

### 3. **Esperas Explícitas**
- Mayor estabilidad en tests
- Reducción de falsos positivos
- Mejor manejo de elementos dinámicos

## 🔍 Buenas Prácticas Implementadas

1. **Limpieza de recursos**: `@AfterEach` cierra el navegador
2. **Maximización de ventana**: Mejor visibilidad de elementos
3. **Esperas explícitas**: Evita errores de sincronización
4. **Localizadores robustos**: Uso de IDs y CSS selectors
5. **Assertions claras**: Verificaciones específicas y descriptivas

## 🚨 Posibles Mejoras Futuras

1. **Implementar Page Object Model**
2. **Agregar más casos de prueba** (login fallido, validaciones, etc.)
3. **Integración con CI/CD**
4. **Reportes HTML** con Allure o ExtentReports
5. **Tests en múltiples navegadores**
6. **Configuración de entornos** (dev, test, prod)

## 📚 Referencias

- [Selenium WebDriver Documentation](https://selenium-python.readthedocs.io/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Maven Getting Started](https://maven.apache.org/guides/getting-started/)
- [SauceDemo Test Site](https://www.saucedemo.com/)

---

**Autor**: Franco  
**Fecha**: Octubre 2025  
**Proyecto**: Testing Automatizado - Facultad