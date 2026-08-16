package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import software.plusminus.browser.BrowserLog;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
public class SeleniumBrowserLog implements BrowserLog {

    private SeleniumBrowser browser;

    @Override
    public List<String> readAll() {
        LogEntries logEntries = browser.driver().manage().logs()
                .get(LogType.BROWSER);
        return logEntries.getAll().stream()
                .map(LogEntry::getMessage)
                .filter(browser.settings().logsFilter())
                .collect(Collectors.toList());
    }

    @Override
    public void clear() {
        readAll();
    }
}
