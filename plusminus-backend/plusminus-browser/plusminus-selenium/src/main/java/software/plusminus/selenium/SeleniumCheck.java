package software.plusminus.selenium;

import lombok.experimental.UtilityClass;
import software.plusminus.browser.Element;
import software.plusminus.browser.Visibility;

import java.util.List;

@UtilityClass
public class SeleniumCheck {

    private static final String MESSAGE = "waited %s%s elements but was: %s total elements "
            + "(%s displayed and %s hidden)";

    public void checkUrl(String expectedUrl, String currentUrl) {
        if (expectedUrl.equals(currentUrl)) {
            return;
        }
        String message = "expected url was " + expectedUrl + " but current url is " + currentUrl;
        throw new AssertionError(message);
    }

    public String buildElementsCountMessage(int expectedMin, int expectedMax, Visibility expectedVisibility,
                                            List<Element> elements) {
        long all = elements.size();
        long displayed = countByVisible(elements, Visibility.DISPLAYED);
        long hidden = countByVisible(elements, Visibility.HIDDEN);
        return String.format(MESSAGE,
                sizeToText(expectedMin, expectedMax),
                expectedVisibility == Visibility.ALL ? "" : " " + expectedVisibility.toString().toLowerCase(),
                all, displayed, hidden);
    }

    private long countByVisible(List<Element> elements, Visibility visibility) {
        return elements.stream()
                .filter(visibility::check)
                .count();
    }

    private String sizeToText(int min, int max) {
        if (min == max) {
            return "for " + min;
        }
        return "from " + min + " to " + max;
    }
}
