package software.plusminus.selenium;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import software.plusminus.browser.Browser;
import software.plusminus.browser.BrowserCookies;
import software.plusminus.browser.BrowserSettings;
import software.plusminus.browser.Element;
import software.plusminus.browser.Page;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
        Element htmlElement = page.find("html");
        assertEquals("Test page", htmlElement.text());
    }

    @Test
    void refresh() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");
        Page page = browser.refresh();
        assertEquals("Test page", page.find("html").text());
    }

    @Test
    void currentPageAndUrl() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");
        Page page = browser.currentPage();
        assertEquals("Test page", page.find("html").text());
        assertTrue(browser.url().endsWith("/index.html"), "unexpected url: " + browser.url());
    }

    @Test
    void title() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/elements.html");
        assertEquals("Elements page", browser.title());
    }

    @Test
    void attribute() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/form.html");
        Element remember = page.find("input[name=remember]");
        assertEquals("checkbox", remember.attribute("type"));
        assertEquals("yes", remember.attribute("value"));
        assertEquals("yes", remember.value());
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
        assertEquals("Test page", page.find("html").text());
    }

    @Test
    void moveAndDragElements() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/elements.html");
        Element source = page.find("#source");
        Element target = page.find("#target");
        browser.moveToElement(source);
        browser.dragAndDrop(source, target);
        assertNotNull(page.find("#target"));
    }

    @Test
    void openAndClose() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.open();
        assertNotNull(browser.url());
        browser.close();
    }

    @Test
    void isUsableFromASpawnedThread() throws Exception {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        browser.go("/index.html");

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            String url = executor.submit(browser::url).get();
            assertTrue(url.endsWith("/index.html"), "unexpected url: " + url);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void absoluteUrl() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("http://localhost:8080/index.html");
        assertEquals("Test page", page.find("html").text());
    }

    @Test
    void noReloadWhenUrlUnchanged() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080).forcePageReload(false));
        browser.go("/index.html");
        browser.go("/index.html");
        Page page = browser.go("/elements.html");
        assertNotNull(page.find("#source"));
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
        assertThrows(AssertionError.class, () -> page.find("html"));
    }

    @Test
    void findsElementByText() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/form.html");
        assertEquals("Sign in", page.find("button", "Sign in").text());
    }

    @Test
    void findsControlByLabel() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/form.html");
        page.find().byLabel("Email").one().sendKeys("user@example.com");
        assertEquals("user@example.com", page.find("#email").value());
        assertEquals("yes", page.find().byLabel("Remember me").one().value());
    }

    @Test
    void findsControlWrappedTogetherWithLabel() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/form.html");
        page.find().byLabel("Nickname").one().sendKeys("bob");
        assertEquals("bob", page.find("#nickname").value());
        page.find().byLabel("Comment").one().sendKeys("hi");
        assertEquals("hi", page.find("#comment").value());
    }

    @Test
    void wrapperLookupDoesNotLeakIntoLabelsThatOwnTheirControl() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080).timeoutInSeconds(1));
        Page page = browser.go("/form.html");
        // "Remember me" nests its checkbox, so the next sibling must not be searched
        assertEquals("yes", page.find().byLabel("Remember me").one().value());
        // "Email" points at its input through for=..., same story
        page.find().byLabel("Email").one().sendKeys("user@example.com");
        assertEquals("user@example.com", page.find("#email").value());
    }

    @Test
    void labelLookupIsScopedToTheElement() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/form.html");
        page.find().byLabel("Amount").many(2);
        Element secondRow = page.find("#second-row");
        secondRow.find().byLabel("Amount").one().sendKeys("42");
        assertEquals("42", page.find("#second-amount").value());
        assertEquals("", page.find("#first-amount").value());
    }

    @Test
    void labelLookupIsLazy() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080).timeoutInSeconds(1));
        Page page = browser.go("/form.html");
        page.find().byLabel("No such label").none();
        assertThrows(RuntimeException.class, () -> page.find().byLabel("No such label").one());
    }

    @Test
    void elementCountMismatchBuildsMessage() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080).timeoutInSeconds(1));
        Page page = browser.go("/index.html");
        assertThrows(RuntimeException.class,
                () -> page.find().bySelector("nosuchtag").atLeastOne());
        assertThrows(RuntimeException.class,
                () -> page.find().bySelector("nosuchtag").includeHidden().many(2));
    }
}
