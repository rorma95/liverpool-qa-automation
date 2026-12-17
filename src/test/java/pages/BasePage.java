package pages;

import java.time.Duration;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

/*
 * Unica clase que habla con selenium las paginas solo llaman a estos metodos.
 */

public abstract class BasePage {

    protected static WebDriver driver;   // compartido por todas las páginas

    private static final String PROFILE_DIR = "C:\\liverpool-qa-profile";   // perfil con la sesion guardada
    private static final Duration NORMAL = Duration.ofSeconds(10);          // elemento que SI debe aparecer
    private static final Duration BRIEF = Duration.ofSeconds(3);            // elemento OPCIONAL seleccionar talla
    private static final Duration HOVER_WAIT = Duration.ofSeconds(5);       // cuanto se espera al menu tras cada intento de hover
    private static final int HOVER_ATTEMPTS = 3;

    private static final By OVERLAY_CLOSE = By.xpath("//button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'aceptar') " +
        "or contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'entendido') " +
        "or contains(@aria-label,'close') or contains(@aria-label,'cerrar')]");

    /** Plan B del hover: lanza por JavaScript los eventos de "mouse encima" sobre el elemento. */
    private static final String JS_HOVER =
        "var el = arguments[0];" +
        "['mouseover', 'mouseenter', 'mousemove'].forEach(function (type) {" +
        "  el.dispatchEvent(new MouseEvent(type, {bubbles: type !== 'mouseenter', cancelable: true, view: window}));" +
        "});";

    public static void startBrowser(boolean conSesion) {
        closeBrowser();
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments(conSesion ? "--user-data-dir=" + PROFILE_DIR : "--incognito");
        options.addArguments("--disable-backgrounding-occluded-windows", "--disable-renderer-backgrounding",
                             "--disable-background-timer-throttling", "--disable-features=CalculateNativeWinOcclusion");
        LoggingPreferences logs = new LoggingPreferences();         // Guarda los errores de la consola del navegador
        logs.enable(LogType.BROWSER, Level.SEVERE);
        options.setCapability("goog:loggingPrefs", logs);
        driver = new ChromeDriver(options);
    }

    public static void closeBrowser() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException ignored) {
            } finally {                //no debe tumbar los escenarios siguientes
                driver = null;
            }
        }
    }

    public static WebDriver getDriver() {
        return driver;
    }

    public static void navigateTo(String url) {
        driver.get(url);
    }

    public static String getCurrentUrl() {
        return driver != null ? driver.getCurrentUrl() : "";
    }

    public static String diagnostico() {        // Resumen para los fallos
        if (driver == null) {
            return "(no hay navegador abierto)";
        }
        StringBuilder texto = new StringBuilder();
        try {
            texto.append("URL: ").append(driver.getCurrentUrl()).append('\n');
            texto.append("Titulo: ").append(driver.getTitle()).append('\n');
            List<LogEntry> errores = driver.manage().logs().get(LogType.BROWSER).getAll();
            texto.append("Errores de consola: ").append(errores.size()).append('\n');
            for (LogEntry error : errores.stream().limit(10).toList()) {
                String mensaje = error.getMessage();
                texto.append("  - ").append(mensaje.length() > 300 ? mensaje.substring(0, 300) + "..." : mensaje).append('\n');
            }
        } catch (RuntimeException e) {
            texto.append("(no se pudo leer el estado del navegador: ").append(e.getMessage()).append(")\n");
        }
        return texto.toString();
    }

    private static WebDriverWait waiter(Duration timeout) {
        WebDriverWait wait = new WebDriverWait(driver, timeout);   // se crea con el driver ACTUAL
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    protected WebElement find(By locator) {
        return waiter(NORMAL).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void waitUntilVisible(By locator) {
        find(locator);
    }

    protected boolean isVisible(By locator) {
        return isVisible(locator, NORMAL);
    }

    protected boolean isVisibleBriefly(By locator) {
        return isVisible(locator, BRIEF);
    }

    private boolean isVisible(By locator, Duration timeout) {
        try {
            waiter(timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isDisplayedNow(By locator) {
        return !findAllVisible(locator).isEmpty();
    }

    protected boolean waitUntilTrue(BooleanSupplier condition) {
        return waitUntil(condition, NORMAL);
    }

    private boolean waitUntil(BooleanSupplier condition, Duration timeout) {
        try {
            return waiter(timeout).until(d -> condition.getAsBoolean());
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean waitUrlContains(String fragment) {
        try {
            return waiter(NORMAL).until(ExpectedConditions.urlContains(fragment));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected WebElement findVisible(By locator) {
        return waiter(NORMAL).until(d -> {
            for (WebElement el : d.findElements(locator)) {
                try {
                    if (el.isDisplayed()) return el;
                } catch (StaleElementReferenceException e) { }// reintenta 
            }
            return null;
        });
    }

 protected List<WebElement> findAllVisible(By locator) {
        return driver.findElements(locator).stream().filter(el -> {
            try {
                return el.isDisplayed();
            } catch (StaleElementReferenceException e) {
                return false;
            }
        }).toList();
    }

    protected String textIfPresent(By locator) {
        List<WebElement> found = driver.findElements(locator);
        return found.isEmpty() ? "" : found.get(0).getText().trim();
    }

    protected void click(By locator) {
        WebElement el = waiter(NORMAL).until(ExpectedConditions.elementToBeClickable(locator));
        js("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            dismissOverlays();   // si algo tapa el elemento, se cierra y se hace el clic por JavaScript
            js("arguments[0].click();", el);
        }
    }

    protected void clickVisible(By locator) {
        waiter(NORMAL).until(d -> {
            for (WebElement el : d.findElements(locator)) {
                try {
                    if (el.isDisplayed() && el.isEnabled()) {
                        el.click();
                        return true;
                    }
                } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                    // Si el DOM cambia se reintenta en la siguiente vuelta
                }
            }
            return false;
        });
    }

    // clic por JavaScript: va directo al enlace, sin depender de dónde quede el cursor
    protected void clickByScript(By locator) {
        waiter(NORMAL).until(d -> {
            for (WebElement el : d.findElements(locator)) {
                if (el.isDisplayed()) {
                    js("arguments[0].click();", el);
                    return true;
                }
            }
            return false;
        });
    }

    protected void type(By locator, String text) {
        WebElement el = find(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected void typeAndEnter(By locator, String text) {
        type(locator, Keys.chord(Keys.CONTROL, "a") + Keys.BACK_SPACE + text + Keys.ENTER);
    }

    // Menus que abren cuando el mouse pasa por encima
    protected void hoverUntilVisible(By trigger, By expected) {
        for (int attempt = 1; attempt <= HOVER_ATTEMPTS; attempt++) {
            moveMouseIn(findVisible(trigger));
            if (waitUntil(() -> isDisplayedNow(expected), HOVER_WAIT)) {
                return;
            }
        }
        throw new TimeoutException("Al pasar el mouse por " + trigger + " no apareció " + expected);
    }

    // Entra a la opción por su costado y a su misma altura, para no pasar encima de otras opciones del menú.
    private void moveMouseIn(WebElement el) {
        try {
            new Actions(driver).moveToElement(el, 400, 0).pause(Duration.ofMillis(200)).perform();
        } catch (WebDriverException ignored) {
        }
        new Actions(driver).moveToElement(el).moveByOffset(2, 1).perform();
    }

    private void dismissOverlays() {
        for (WebElement boton : driver.findElements(OVERLAY_CLOSE)) {
            try {
                if (boton.isDisplayed()) {
                    js("arguments[0].click();", boton);
                    return;
                }
            } catch (StaleElementReferenceException e) { }
        }
    }

    private static void js(String script, Object... args) {
        ((JavascriptExecutor) driver).executeScript(script, args);
    }
}
