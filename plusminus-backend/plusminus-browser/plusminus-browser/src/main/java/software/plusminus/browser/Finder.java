package software.plusminus.browser;

public interface Finder {

    Find find();

    default ElementCollector find(String cssSelector) {
        return find().bySelector(cssSelector);
    }

    default ElementCollector find(String htmlTag, String text) {
        return find().byText(htmlTag, text);
    }

    default Find findWithLabel(String label) {
        Element labelElement = find().byText("label", label).one();
        return labelElement.parent().find();
    }
}
