package software.plusminus.browser;

public interface Element extends Finder {

    Element parent();

    String text();

    String value();

    void click();

    void clear();

    void sendKeys(CharSequence... keys);

    boolean isDisplayed();

}
