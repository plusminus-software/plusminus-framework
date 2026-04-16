package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import software.plusminus.browser.ElementCollector;
import software.plusminus.browser.Find;

@AllArgsConstructor
public class SeleniumFind implements Find {

    private SeleniumBrowser browser;
    private SearchContext searchContext;

    @Override
    public ElementCollector bySelector(String cssSelector) {
        By by = By.cssSelector(cssSelector);
        return new SeleniumElementCollector(browser, searchContext, by);
    }

    @Override
    public ElementCollector byText(String htmlTag, String text) {
        By by = By.xpath(".//" + htmlTag + "[normalize-space() = '" + text + "']");
        return new SeleniumElementCollector(browser, searchContext, by);
    }
}
