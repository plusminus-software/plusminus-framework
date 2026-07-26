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
page.find("input[name=email]").sendKeys("user@example.com");
page.find("button", "Sign in").click();     // a <button> with that exact text
```

`find(..)` returns the one matching element, waiting up to `timeoutInSeconds` for it and
failing unless there is exactly one match. When you need a different lookup strategy or a
different number of matches, `find()` opens the full chain — `bySelector(..)`,
`byText(..)`, `byLabel(..)` — each returning an `ElementCollector`.

`ElementCollector` verifies cardinality while collecting, turning lookups into assertions:

```java
page.find().bySelector(".error").none();                    // fails if any error is shown
List<Element> rows = page.find().bySelector("tr").min(2);   // at least two rows expected
page.find().byLabel("Password").one().sendKeys("secret");   // the control a <label> belongs to
browser.cookies().add("token", "abc123");
```

Because `Element` is a `Finder` too, any lookup can be scoped to a subtree:
`page.find("#second-row").find().byLabel("Amount").one()` returns the control inside that
row, even when other rows carry the same label. `byLabel(..)` matches the label's text exactly
and resolves three associations:

1. a `<label for=..>` pointing at an `id`;
2. an `input` / `select` / `textarea` nested inside the label;
3. a label that does neither — the control is then looked for in the label's next sibling
   element, which covers CSS frameworks that wrap the pair instead of linking it:
   `<div class="field"><label>Name</label><div class="control"><input></div></div>`.

The third rule only applies to labels that own their control in no other way, so a `for=..`
or a nested control always wins.

An `Element` reports its state through `text()`, `attribute(..)` and `value()` (a shortcut
for `attribute("value")`), while the browser tells where it currently is through `url()`
and `title()`:

```java
Element logo = page.find("a.logo img");
assertEquals("/images/logo.png", logo.attribute("src"));
assertEquals("Sign in - Example", browser.title());
```

Other niceties include `includeHidden()` / `onlyHidden()` visibility filters, window helpers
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
