package software.plusminus.browser;

import java.util.List;

public interface ElementCollector {

    ElementCollector includeHidden();

    ElementCollector onlyHidden();

    default Element one() {
        return many(1).get(0);
    }

    default List<Element> min(int minSize) {
        return many(minSize, Integer.MAX_VALUE);
    }

    default List<Element> atLeastOne() {
        return min(1);
    }

    default List<Element> max(int maxSize) {
        return many(0, maxSize);
    }

    default void none() {
        max(0);
    }

    default List<Element> many(int size) {
        return many(size, size);
    }

    List<Element> many(int min, int max);

}
