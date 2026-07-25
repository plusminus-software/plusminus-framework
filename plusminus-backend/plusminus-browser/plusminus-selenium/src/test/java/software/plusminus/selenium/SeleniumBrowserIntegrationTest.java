package software.plusminus.selenium;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import software.plusminus.browser.Browser;
import software.plusminus.browser.BrowserCookies;
import software.plusminus.browser.BrowserSettings;
import software.plusminus.browser.Element;
import software.plusminus.browser.Page;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class SeleniumBrowserIntegrationTest {

    @Test
    void indexPage() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/index.html");
        Element htmlElement = page.find("html").one();
        assertEquals("Test page", htmlElement.text());
    }

    @Test
    void refresh() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");
        Page page = browser.refresh();
        assertEquals("Test page", page.find("html").one().text());
    }

    @Test
    void currentPageAndUrl() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");
        Page page = browser.currentPage();
        assertEquals("Test page", page.find("html").one().text());
        assertTrue(browser.url().endsWith("/index.html"), "unexpected url: " + browser.url());
    }

    @Test
    void cookies() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");
        BrowserCookies cookies = browser.cookies();
        cookies.clear();
        cookies.add("token", "abc123");
        Map<String, String> all = cookies.getAll();
        assertEquals("abc123", all.get("token"));
        cookies.clear();
        assertTrue(browser.cookies().getAll().isEmpty());
    }

    @Test
    void windowModes() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");
        browser.hideWindow();
        browser.mobileWindow();
        browser.desktopWindow();
    }

    @Test
    void mobileAndHiddenWindowViaSettings() {
        Browser browser = Browser.create(BrowserSettings.build()
                .port(8080)
                .hideWindow(true)
                .mobileWindow(true));
        Page page = browser.go("/index.html");
        assertEquals("Test page", page.find("html").one().text());
    }

    @Test
    void moveAndDragElements() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/elements.html");
        Element source = page.find("#source").one();
        Element target = page.find("#target").one();
        browser.moveToElement(source);
        browser.dragAndDrop(source, target);
        assertNotNull(page.find("#target").one());
    }

    @Test
    void openAndClose() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.open();
        assertNotNull(browser.url());
        browser.close();
    }

    @Test
    void absoluteUrl() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("http://localhost:8080/index.html");
        assertEquals("Test page", page.find("html").one().text());
    }

    @Test
    void noReloadWhenUrlUnchanged() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080).forcePageReload(false));
        browser.go("/index.html");
        browser.go("/index.html");
        Page page = browser.go("/elements.html");
        assertNotNull(page.find("#source").one());
    }

    @Test
    void errorsInLogsAreDetected() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        assertThrows(AssertionError.class, () -> browser.go("/console-error.html"));
    }

    @Test
    void stalePageIsRejected() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/index.html");
        browser.go("/elements.html");
        assertThrows(AssertionError.class, () -> page.find("html").one());
    }

    @Test
    void findsElementByText() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/form.html");
        assertEquals("Sign in", page.get("button", "Sign in").text());
    }

    @Test
    void elementCountMismatchBuildsMessage() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080).timeoutInSeconds(1));
        Page page = browser.go("/index.html");
        assertThrows(RuntimeException.class, () -> page.find("nosuchtag").atLeastOne());
        assertThrows(RuntimeException.class, () -> page.find("nosuchtag").includeHidden().many(2));
    }
}
