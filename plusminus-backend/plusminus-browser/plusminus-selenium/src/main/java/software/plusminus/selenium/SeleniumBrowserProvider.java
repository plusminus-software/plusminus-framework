package software.plusminus.selenium;

import software.plusminus.browser.Browser;
import software.plusminus.browser.BrowserProvider;
import software.plusminus.browser.BrowserSettings;

public class SeleniumBrowserProvider implements BrowserProvider {

    @Override
    public Browser create(BrowserSettings settings) {
        return new SeleniumBrowser(settings);
    }
}
