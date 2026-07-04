package software.plusminus.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.AllArgsConstructor;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import software.plusminus.browser.Browser;
import software.plusminus.browser.BrowserCookies;
import software.plusminus.browser.BrowserSettings;
import software.plusminus.browser.Element;
import software.plusminus.browser.Page;

import java.util.List;
import java.util.stream.Collectors;


@SuppressWarnings("checkstyle:ClassDataAbstractionCoupling")
@AllArgsConstructor
public class SeleniumBrowser implements Browser {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private BrowserSettings settings;

    @Override
    public void open() {
        driver();
    }

    @Override
    public void close() {
        driver().quit();
        DRIVER.remove();
    }

    @Override
    public Page go(String url) {
        WebDriver driver = driver();
        url = buildUrl(url);
        if (settings.forcePageReload() || !driver.getCurrentUrl().equals(url)) {
            settings.beforePageLoads().run();
            driver.get(url);
            settings.afterPageLoads().run();
            checkErrorsInLogs();
        }
        if (settings.hideWindow()) {
            hideWindow();
        }
        if (settings.mobileWindow()) {
            mobileWindow();
        } else {
            desktopWindow();
        }
        return new SeleniumPage(this, url);
    }

    @Override
    public Page refresh() {
        WebDriver driver = driver();
        settings.beforePageLoads().run();
        driver.navigate().refresh();
        settings.afterPageLoads().run();
        checkErrorsInLogs();
        return new SeleniumPage(this, driver.getCurrentUrl());
    }

    @Override
    public Page currentPage() {
        return new SeleniumPage(this, driver().getCurrentUrl());
    }

    @Override
    public String url() {
        return driver().getCurrentUrl();
    }

    @Override
    public void hideWindow() {
        driver().manage().window().setPosition(new Point(-2000, 0));
    }

    @Override
    public void desktopWindow() {
        WebDriver.Window window = driver().manage().window();
        Dimension dimension = window.getSize();
        window.setSize(new Dimension(dimension.getHeight() * 16 / 9, dimension.getHeight()));
    }

    @Override
    public void mobileWindow() {
        WebDriver.Window window = driver().manage().window();
        Dimension dimension = window.getSize();
        int height = dimension.getHeight();
        int width = height * 9 / 16;
        if (width > 500) {
            width = 500;
        }
        window.setSize(new Dimension(width, height));
    }

    @Override
    public void moveToElement(Element element) {
        Actions actions = new Actions(driver());
        actions.moveToElement(toSeleniumElement(element).webElement())
                .build().perform();
    }

    @Override
    public void dragAndDrop(Element from, Element to) {
        Actions actions = new Actions(driver());
        actions.dragAndDrop(toSeleniumElement(from).webElement(), toSeleniumElement(to).webElement())
                .build().perform();
    }

    @Override
    public BrowserCookies cookies() {
        return new SeleniumBrowserCookies(this);
    }

    public WebDriver driver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            driver = createDriver();
            DRIVER.set(driver);
        }
        return driver;
    }

    public BrowserSettings settings() {
        return settings;
    }

    private WebDriver createDriver() {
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

    private String buildUrl(String url) {
        if (url.contains("://")) {
            return url;
        }
        return String.format("%s://%s:%s%s",
                settings.protocol(), settings.host(), settings.port(), url);
    }

    private void checkErrorsInLogs() {
        LogEntries logEntries = driver().manage().logs()
                .get(LogType.BROWSER);
        List<String> logs = logEntries.getAll().stream()
                .map(LogEntry::getMessage)
                .filter(settings.logsFilter())
                .collect(Collectors.toList());
        if (!logs.isEmpty()) {
            throw new AssertionError("expected: <no errors in logs> but was: <" + logs + ">");
        }
    }

    private SeleniumElement toSeleniumElement(Element element) {
        return (SeleniumElement) element;
    }
}
