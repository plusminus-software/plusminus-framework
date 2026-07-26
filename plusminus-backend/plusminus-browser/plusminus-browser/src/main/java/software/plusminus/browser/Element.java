package software.plusminus.browser;

public interface Element extends Finder {

    Element parent();

    String text();

    String attribute(String name);

    default String value() {
        return attribute("value");
    }

    void click();

    void clear();

    void sendKeys(CharSequence... keys);

    boolean isDisplayed();

}
