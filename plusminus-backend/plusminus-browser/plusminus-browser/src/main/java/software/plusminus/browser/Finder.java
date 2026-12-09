package software.plusminus.browser;

public interface Finder {

    Find find();

    default Element find(String cssSelector) {
        return find().bySelector(cssSelector).one();
    }

    default Element find(String htmlTag, String text) {
        return find().byText(htmlTag, text).one();
    }
}
