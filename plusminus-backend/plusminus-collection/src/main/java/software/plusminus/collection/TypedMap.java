package software.plusminus.collection;

import com.google.common.collect.Multimap;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

public class TypedMap<V> extends AutoMultimap<Class<?>, V> {

    public TypedMap() {
        this(V::getClass);
    }

    public TypedMap(Function<V, Class<?>> keyExtractor) {
        super(keyExtractor);
    }

    public TypedMap(Function<V, Class<?>> keyExtractor, Multimap<Class<?>, V> delegate) {
        super(keyExtractor, delegate);
    }

    public TypedMap<V> addAll(Collection<V> collection) {
        collection.forEach(this::put);
        return this;
    }

    public Stream<V> streamUp(Class<?> type) {
        return entries().stream()
                .filter(entry -> entry.getKey().isAssignableFrom(type))
                .map(Map.Entry::getValue);
    }

    public Stream<V> streamUp(Object object) {
        return entries().stream()
                .filter(entry -> entry.getKey().isInstance(object))
                .map(Map.Entry::getValue);
    }

    public Stream<V> streamDown(Class<?> type) {
        return entries().stream()
                .filter(entry -> type.isAssignableFrom(entry.getKey()))
                .map(Map.Entry::getValue);
    }

    public Stream<V> streamDown(Object object) {
        return streamDown(object.getClass());
    }
}
