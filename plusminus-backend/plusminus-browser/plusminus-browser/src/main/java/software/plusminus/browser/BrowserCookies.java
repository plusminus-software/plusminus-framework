package software.plusminus.browser;

import java.util.Map;

public interface BrowserCookies {

    void add(String name, String value);

    Map<String, String> getAll();

    void clear();
}
