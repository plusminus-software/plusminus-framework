package software.plusminus.browser;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.function.Predicate;

@Getter
@Setter
@Accessors(fluent = true)
public class BrowserSettings {

    private int timeoutInSeconds = 5;
    private boolean headless = true;
    private boolean forcePageReload = true;
    private Runnable beforePageLoads = () -> { };
    private Runnable afterPageLoads = () -> { };
    private Predicate<String> logsFilter = entry -> true;
    private boolean hideWindow;
    private boolean mobileWindow;
    private String protocol = "http";
    private String host = "localhost";
    private int port;

    public static BrowserSettings build() {
        return new BrowserSettings();
    }
}
