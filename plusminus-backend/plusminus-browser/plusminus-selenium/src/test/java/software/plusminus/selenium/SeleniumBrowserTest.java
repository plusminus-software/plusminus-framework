package software.plusminus.selenium;

import org.junit.jupiter.api.Test;
import software.plusminus.browser.Browser;

import static org.junit.jupiter.api.Assertions.assertSame;

class SeleniumBrowserTest {

    @Test
    void create() {
        Browser browser = Browser.create();
        assertSame(SeleniumBrowser.class, browser.getClass());
    }
}