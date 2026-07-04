package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.Cookie;
import software.plusminus.browser.BrowserCookies;

import java.util.Map;
import java.util.stream.Collectors;

@AllArgsConstructor
public class SeleniumBrowserCookies implements BrowserCookies {

    private SeleniumBrowser browser;

    @Override
    public void add(String name, String value) {
        browser.driver().manage().addCookie(new Cookie(name, value));
    }

    @Override
    public Map<String, String> getAll() {
        return browser.driver().manage().getCookies().stream()
                .collect(Collectors.toMap(Cookie::getName, Cookie::getValue));
    }

    @Override
    public void clear() {
        browser.driver().manage().deleteAllCookies();
    }
}
