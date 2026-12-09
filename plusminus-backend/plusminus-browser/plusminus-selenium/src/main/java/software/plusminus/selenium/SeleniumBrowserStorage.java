package software.plusminus.selenium;

import lombok.AllArgsConstructor;
import org.openqa.selenium.JavascriptExecutor;
import software.plusminus.browser.BrowserStorage;

@AllArgsConstructor
public class SeleniumBrowserStorage implements BrowserStorage {

    private static final String CLEAR_INDEXED_DB =
            "const done = arguments[arguments.length - 1];"
                    + "const denied = e => e && e.name === 'SecurityError';"
                    + "try {"
                    + "  if (location.protocol !== 'http:' && location.protocol !== 'https:') {"
                    + "    done('unavailable'); return;"
                    + "  }"
                    + "  if (!indexedDB || !indexedDB.databases) { done('unsupported'); return; }"
                    + "  indexedDB.databases()"
                    + "    .then(infos => Promise.all(infos.map(info => new Promise((resolve, reject) => {"
                    + "      const open = indexedDB.open(info.name);"
                    + "      open.onerror = () => reject(new Error('cannot open ' + info.name));"
                    + "      open.onblocked = () => reject(new Error('blocked opening ' + info.name));"
                    + "      open.onsuccess = () => {"
                    + "        const db = open.result;"
                    + "        const stores = [...db.objectStoreNames];"
                    + "        if (!stores.length) { db.close(); resolve(); return; }"
                    + "        const tx = db.transaction(stores, 'readwrite');"
                    + "        stores.forEach(store => tx.objectStore(store).clear());"
                    + "        tx.oncomplete = () => { db.close(); resolve(); };"
                    + "        tx.onerror = () => { db.close(); reject(new Error('cannot clear ' + info.name)); };"
                    + "      };"
                    + "    }))))"
                    + "    .then(() => done('success'))"
                    + "    .catch(e => done(denied(e) ? 'unavailable' : String(e.message || e)));"
                    + "} catch (e) { done('unavailable'); }";

    private static final String CLEAR_LOCAL_STORAGE = "try { localStorage.clear(); } catch (e) { }";
    private static final String CLEAR_SESSION_STORAGE = "try { sessionStorage.clear(); } catch (e) { }";

    private SeleniumBrowser browser;

    @Override
    public void clearIndexedDb() {
        Object outcome = ((JavascriptExecutor) browser.driver()).executeAsyncScript(CLEAR_INDEXED_DB);
        if (!"success".equals(outcome)
                && !"unsupported".equals(outcome)
                && !"unavailable".equals(outcome)) {
            throw new IllegalStateException("Failed to clear IndexedDb: " + outcome);
        }
    }

    @Override
    public void clearLocalStorage() {
        ((JavascriptExecutor) browser.driver()).executeScript(CLEAR_LOCAL_STORAGE);
    }

    @Override
    public void clearSessionStorage() {
        ((JavascriptExecutor) browser.driver()).executeScript(CLEAR_SESSION_STORAGE);
    }
}
