package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import software.plusminus.browser.BrowserCookies;

@AllArgsConstructor
public class SeleniumBrowserCookies implements BrowserCookies {

    private SeleniumBrowser browser;

    @Override
    public void clear() {
        browser.driver().manage().deleteAllCookies();
    }
}
