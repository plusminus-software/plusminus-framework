# Plusminus Collection
Set of specific collection implementations

A small Java library with collections that derive their keys automatically from the stored values. Built on top of Google Guava's `Multimap`.

## Collections

### AutoMultimap

A multimap wrapper that computes the key for each value with a key-extractor function, so you only ever `put` values. Backed by a Guava `LinkedListMultimap` by default, or any `Multimap` you pass to the constructor. Also exposes `remove`, `get`, `keySet`, `values`, `entries`, `size`, `isEmpty`, `clear` and `asMultimap`.

```java
AutoMultimap<Integer, String> map = new AutoMultimap<>(Integer::valueOf);
map.put("1");
map.put("2");
map.get(1); // ["1"]
```

### TypedMap

An `AutoMultimap` keyed by `Class<?>`. By default the key is the value's runtime class, or you can supply a custom `Function<V, Class<?>>`. Besides `put` and `addAll`, it supports type-hierarchy lookups:

- `streamUp(Class<?> type)` / `streamUp(Object object)` — streams values stored under supertypes of the given type (keys assignable *from* it)
- `streamDown(Class<?> type)` / `streamDown(Object object)` — streams values stored under subtypes of the given type (keys assignable *to* it)

```java
TypedMap<Object> map = new TypedMap<>();
map.put("hello");
map.put(42);
map.streamDown(CharSequence.class); // stream with "hello"
```

## Getting started

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>software.plusminus</groupId>
    <artifactId>plusminus-collection</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## Building

Requires JDK 8. Build with the Maven wrapper:

```bash
./mvnw clean install
```

The build enforces Checkstyle, PMD, SpotBugs and a JaCoCo coverage minimum.

## License

[Apache License, Version 2.0](LICENSE)
