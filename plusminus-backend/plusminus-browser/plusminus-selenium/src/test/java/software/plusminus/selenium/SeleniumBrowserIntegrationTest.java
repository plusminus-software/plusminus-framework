package software.plusminus.selenium;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import software.plusminus.browser.Browser;
import software.plusminus.browser.BrowserSettings;
import software.plusminus.browser.Element;
import software.plusminus.browser.Page;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class SeleniumBrowserIntegrationTest {

    @Test
    void indexPage() {
        Browser browser = Browser.create(BrowserSettings.build().port(8080));
        Page page = browser.go("/index.html");
        Element htmlElement = page.find("html").one();
        assertEquals("Test page", htmlElement.text());
    }
}
