package software.plusminus.browser;

public interface Find {

    ElementCollector bySelector(String cssSelector);

    ElementCollector byText(String htmlTag, String text);

    ElementCollector byLabel(String label);

}
