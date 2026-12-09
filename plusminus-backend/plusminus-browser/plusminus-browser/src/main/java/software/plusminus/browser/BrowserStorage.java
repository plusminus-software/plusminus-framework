package software.plusminus.browser;

public interface BrowserStorage {

    void clearIndexedDb();

    void clearLocalStorage();

    void clearSessionStorage();
}
