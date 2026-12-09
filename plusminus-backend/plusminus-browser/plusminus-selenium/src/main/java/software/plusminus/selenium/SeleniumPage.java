package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.WebDriver;
import software.plusminus.browser.Find;
import software.plusminus.browser.Page;

@AllArgsConstructor
public class SeleniumPage implements Page {

    private SeleniumBrowser browser;
    private String url;

    @Override
    public Find find() {
        WebDriver driver = browser.driver();
        SeleniumCheck.checkUrl(url, driver.getCurrentUrl());
        return new SeleniumFind(browser, browser.driver());
    }
}
