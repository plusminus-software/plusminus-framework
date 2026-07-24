# plusminus-browser
Make Selenium easier to work with.

Plusminus Browser provides a small, fluent API for driving a web browser in tests:
open a page, find elements by CSS selector or by text, and assert how many matches
you expect — all through provider-agnostic interfaces. The Selenium module implements
these interfaces on top of WebDriver (Chrome, with drivers resolved automatically by
WebDriverManager) and is discovered via Java's `ServiceLoader`, so simply having it
on the classpath makes `Browser.create()` work.

## Modules

| Module | Description |
|--------|-------------|
| `plusminus-browser` | Provider-agnostic API: `Browser`, `Page`, `Find`, `Finder`, `Element`, `ElementCollector`, `BrowserCookies`, `BrowserSettings`, `BrowserProvider` |
| `plusminus-selenium` | Selenium WebDriver implementation (`SeleniumBrowser`, `SeleniumPage`, `SeleniumElement`, ...) registered as a `BrowserProvider` |

## Fluent browsing and element lookup

Create a browser, open a page and interact with elements. Relative URLs are resolved
against the `protocol`, `host` and `port` from `BrowserSettings`:

```java
Browser browser = Browser.create(BrowserSettings.build().port(8080));
Page page = browser.go("/login.html");
page.find("input[name=email]").one().sendKeys("user@example.com");
page.find("button", "Sign in").one().click();   // finds a <button> by its text
```

`ElementCollector` verifies cardinality while collecting, turning lookups into assertions:

```java
page.find(".error").none();                 // fails if any error is shown
List<Element> rows = page.find("tr").min(2); // at least two rows expected
browser.cookies().add("token", "abc123");
```

Other niceties include `findWithLabel(..)` for form fields next to a `<label>`,
`includeHidden()` / `onlyHidden()` visibility filters, window helpers
(`mobileWindow()`, `desktopWindow()`, `hideWindow()`), `moveToElement(..)`,
`dragAndDrop(..)`, and automatic failure whenever the browser console has any
entries. Note the default `logsFilter` is `entry -> true`, so `go(..)` / `refresh(..)`
fail on **any** console message — not only `SEVERE`/error entries but also `WARNING`
and informational ones. Narrow it via `BrowserSettings.logsFilter(..)` (for example, to
keep only `SEVERE` messages) if less strict behavior is desired.

## Getting started

Add the Selenium implementation to your project (it brings in the `plusminus-browser`
API transitively):

```xml
<dependency>
    <groupId>software.plusminus</groupId>
    <artifactId>plusminus-selenium</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## Building

The project requires JDK 8. Build with the Maven wrapper:

```bash
./mvnw clean install
```

The build enforces Checkstyle, PMD, SpotBugs and a JaCoCo coverage minimum.

## License

This project is licensed under the terms described in the [LICENSE](LICENSE) file.
