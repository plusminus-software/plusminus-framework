package software.plusminus.browser;

import java.util.Iterator;
import java.util.ServiceLoader;

public interface Browser {

    void open();

    void close();

    Page go(String url);

    Page refresh();

    Page currentPage();

    String url();

    String title();

    void hideWindow();

    void desktopWindow();

    void mobileWindow();

    void moveToElement(Element element);

    void dragAndDrop(Element from, Element to);

    BrowserCookies cookies();

    BrowserStorage storage();

    BrowserLog log();

    static Browser create() {
        return create(new BrowserSettings());
    }

    static Browser create(BrowserSettings settings) {
        ServiceLoader<BrowserProvider> loader = ServiceLoader.load(BrowserProvider.class);
        Iterator<BrowserProvider> iterator = loader.iterator();
        if (!iterator.hasNext()) {
            throw new IllegalStateException("No BrowserProvider found");
        }
        BrowserProvider provider = iterator.next();
        if (iterator.hasNext()) {
            throw new IllegalStateException("Multiple BrowserProviders found");
        }

        return provider.create(settings);
    }
}
