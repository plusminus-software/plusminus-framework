package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;
import software.plusminus.browser.Element;
import software.plusminus.browser.ElementCollector;
import software.plusminus.browser.Visibility;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
public class SeleniumElementCollector implements ElementCollector {

    private SeleniumBrowser browser;
    private SearchContext searchContext;
    private By by;
    private Visibility visibility;

    public SeleniumElementCollector(SeleniumBrowser browser, SearchContext searchContext, By by) {
        this(browser, searchContext, by, Visibility.DISPLAYED);
    }

    @Override
    public ElementCollector includeHidden() {
        this.visibility = Visibility.ALL;
        return this;
    }

    @Override
    public ElementCollector onlyHidden() {
        this.visibility = Visibility.HIDDEN;
        return this;
    }

    @Override
    public List<Element> many(int min, int max) {
        waitForPage();
        waitForElement(min, max);
        waitForElement(min, max);
        List<Element> elements = findElements();
        if (!checkSize(elements.size(), min, max)) {
            throw new AssertionError(SeleniumCheck.buildElementsCountMessage(min, max, visibility, elements));
        }
        return elements;
    }

    private void waitForPage() {
        new WebDriverWait(browser.driver(), browser.settings().timeoutInSeconds())
                .until((ExpectedCondition<Boolean>) wd ->
                        ((JavascriptExecutor) wd)
                                .executeScript("return document.readyState")
                                .equals("complete"));
    }

    private void waitForElement(int min, int max) {
        try {
            new WebDriverWait(browser.driver(), browser.settings().timeoutInSeconds()).until(d -> {
                int actualSize = findElements().size();
                return actualSize >= min && actualSize <= max;
            });
        } catch (TimeoutException e) {
            List<Element> elements = findElements();
            throw new TimeoutException(SeleniumCheck.buildElementsCountMessage(min, max, visibility, elements), e);
        }
    }

    private List<Element> findElements() {
        return searchContext.findElements(by).stream()
                .map(webElement -> new SeleniumElement(browser, webElement))
                .filter(this::checkVisibility)
                .collect(Collectors.toList());
    }

    private boolean checkVisibility(Element element) {
        try {
            return visibility.check(element);
        } catch (StaleElementReferenceException e) {
            // The element was removed from the DOM between findElements and the visibility check
            return false;
        }
    }

    private boolean checkSize(int size, int min, int max) {
        return size >= min && size <= max;
    }
}
