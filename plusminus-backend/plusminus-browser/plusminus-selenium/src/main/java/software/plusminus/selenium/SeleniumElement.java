package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import lombok.experimental.Delegate;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import software.plusminus.browser.Element;
import software.plusminus.browser.Find;
import software.plusminus.browser.Visibility;

@AllArgsConstructor
public class SeleniumElement implements Element, WebElement {

    private SeleniumBrowser browser;
    @Delegate
    private WebElement webElement;

    @Override
    public Find find() {
        return new SeleniumFind(browser, webElement);
    }

    @Override
    public Element parent() {
        By by = By.xpath("./..");
        return new SeleniumElementCollector(browser, webElement, by, Visibility.ALL).one();
    }

    @Override
    public String text() {
        return webElement.getText();
    }

    @Override
    public String attribute(String name) {
        return getAttribute(name);
    }

    public WebElement webElement() {
        return webElement;
    }
}
