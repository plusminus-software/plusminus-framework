package software.plusminus.browser;

public enum Visibility {

    DISPLAYED,
    HIDDEN,
    ALL;

    public boolean check(Element element) {
        if (this == DISPLAYED) {
            return element.isDisplayed();
        }
        if (this == HIDDEN) {
            return !element.isDisplayed();
        }
        return true;
    }
}
