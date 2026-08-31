package software.plusminus.selenium;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import software.plusminus.browser.Browser;
import software.plusminus.browser.BrowserSettings;
import software.plusminus.browser.BrowserStorage;
import software.plusminus.browser.Page;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class SeleniumBrowserStorageAndLogsIntegrationTest {

    private Browser browser() {
        return Browser.create(BrowserSettings.build().port(8080));
    }

    @Test
    void clearsStorageWhileAConnectionIsOpen() {
        Browser browser = browser();
        Page written = browser.go("/storage.html");
        assertEquals("written", written.find("#state").text());
        assertEquals("rows=1 local=stored session=stored",
                browser.go("/storage-check.html").find("#result").text());

        browser.go("/storage.html");
        BrowserStorage storage = browser.storage();
        storage.clearIndexedDb();
        storage.clearLocalStorage();
        storage.clearSessionStorage();

        assertEquals("rows=0 local=null session=null",
                browser.go("/storage-check.html").find("#result").text());
    }

    @Test
    void clearsStorageOnAnOpaqueOriginWithoutFailing() {
        Browser browser = browser();
        ((SeleniumBrowser) browser).driver().get("data:,");
        BrowserStorage storage = browser.storage();

        assertDoesNotThrow(storage::clearIndexedDb);
        assertDoesNotThrow(storage::clearLocalStorage);
        assertDoesNotThrow(storage::clearSessionStorage);
    }

    @Test
    void readsErrorsLoggedWithoutNavigating() {
        Browser browser = browser();
        Page page = browser.go("/storage.html");
        page.find("#log").click();

        List<String> errors = browser.log().readAll();
        assertEquals(1, errors.size(), "unexpected entries: " + errors);
        assertTrue(errors.get(0).contains("error after the last navigation"),
                "unexpected entry: " + errors.get(0));

        assertTrue(browser.log().readAll().isEmpty());
    }

    @Test
    void clearDropsEntries() {
        Browser browser = browser();
        Page page = browser.go("/storage.html");
        page.find("#log").click();

        browser.log().clear();

        assertTrue(browser.log().readAll().isEmpty());
    }
}
