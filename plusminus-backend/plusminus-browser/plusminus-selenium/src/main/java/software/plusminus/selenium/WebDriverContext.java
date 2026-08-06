package software.plusminus.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import software.plusminus.browser.BrowserSettings;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
final class WebDriverContext {

    private static final ThreadLocal<WebDriver> CURRENT_DRIVER = new InheritableThreadLocal<>();
    private static final ThreadLocal<Boolean> CURRENT_HEADLESS = new InheritableThreadLocal<>();
    private static final Set<WebDriver> ALL_DRIVERS = ConcurrentHashMap.newKeySet();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(WebDriverContext::quitAll, "selenium-driver-cleanup"));
    }

    private WebDriverContext() {
    }

    static WebDriver provide(BrowserSettings settings) {
        WebDriver driver = CURRENT_DRIVER.get();
        if (driver != null && CURRENT_HEADLESS.get() != settings.headless()) {
            close();
            driver = null;
        }
        if (driver == null) {
            driver = createDriver(settings);
            ALL_DRIVERS.add(driver);
            CURRENT_DRIVER.set(driver);
            CURRENT_HEADLESS.set(settings.headless());
        }
        return driver;
    }

    static void close() {
        WebDriver driver = CURRENT_DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                ALL_DRIVERS.remove(driver);
                CURRENT_DRIVER.remove();
                CURRENT_HEADLESS.remove();
            }
        }
    }

    private static WebDriver createDriver(BrowserSettings settings) {
        try {
            WebDriverManager.chromedriver().setup();
        } catch (Exception e) {
            WebDriverManager.chromedriver().clearDriverCache().setup();
        }
        ChromeOptions chromeOptions = new ChromeOptions();
        if (settings.headless()) {
            chromeOptions.addArguments("--headless", "--disable-gpu", "--window-size=1920,1200",
                    "--ignore-certificate-errors", "--silent");
        }
        return new ChromeDriver(chromeOptions);
    }

    private static void quitAll() {
        ALL_DRIVERS.forEach(driver -> {
            try {
                driver.quit();
            } catch (RuntimeException e) {
                log.warn("Failed to quit WebDriver during shutdown", e);
            }
        });
        ALL_DRIVERS.clear();
    }
}
