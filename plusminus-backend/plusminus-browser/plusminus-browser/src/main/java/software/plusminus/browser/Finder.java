package software.plusminus.browser;

public interface Finder {

    Find find();

    default ElementCollector find(String cssSelector) {
        return find().bySelector(cssSelector);
    }

    default ElementCollector find(String htmlTag, String text) {
        return find().byText(htmlTag, text);
    }

    default Element get(String cssSelector) {
        return find(cssSelector).one();
    }

    default Element get(String htmlTag, String text) {
        return find(htmlTag, text).one();
    }
}
