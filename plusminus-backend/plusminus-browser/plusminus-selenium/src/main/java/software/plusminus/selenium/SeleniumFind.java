package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import software.plusminus.browser.ElementCollector;
import software.plusminus.browser.Find;

@AllArgsConstructor
public class SeleniumFind implements Find {

    private static final String[] LABELLED_TAGS = {"input", "select", "textarea"};

    private SeleniumBrowser browser;
    private SearchContext searchContext;

    @Override
    public ElementCollector bySelector(String cssSelector) {
        By by = By.cssSelector(cssSelector);
        return new SeleniumElementCollector(browser, searchContext, by);
    }

    @Override
    public ElementCollector byText(String htmlTag, String text) {
        By by = By.xpath(".//" + htmlTag + "[normalize-space() = " + toXpathLiteral(text) + "]");
        return new SeleniumElementCollector(browser, searchContext, by);
    }

    @Override
    public ElementCollector byLabel(String label) {
        String labelPath = "label[normalize-space() = " + toXpathLiteral(label) + "]";
        StringBuilder xpath = new StringBuilder(".//*[@id = //" + labelPath + "/@for]");
        for (String tag : LABELLED_TAGS) {
            xpath.append(" | .//").append(labelPath).append("//").append(tag);
        }
        return new SeleniumElementCollector(browser, searchContext, By.xpath(xpath.toString()));
    }

    private String toXpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        StringBuilder literal = new StringBuilder("concat(");
        String[] parts = value.split("'", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                literal.append(", \"'\", ");
            }
            literal.append('\'').append(parts[i]).append('\'');
        }
        literal.append(')');
        return literal.toString();
    }
}
