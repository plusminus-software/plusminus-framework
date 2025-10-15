package software.plusminus.collection;

import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Multimap;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class AutoMultimap<K, V> {

    private Multimap<K, V> delegate;
    private Function<V, K> keyExtractor;

    public AutoMultimap(Function<V, K> keyExtractor) {
        this(keyExtractor, LinkedListMultimap.create());
    }

    public AutoMultimap(Function<V, K> keyExtractor, Multimap<K, V> delegate) {
        this.keyExtractor = keyExtractor;
        this.delegate = delegate;
    }

    public void put(V value) {
        delegate.put(keyExtractor.apply(value), value);
    }

    public void remove(V value) {
        delegate.remove(keyExtractor.apply(value), value);
    }

    public Collection<V> get(K key) {
        return delegate.get(key);
    }

    public Multimap<K, V> asMultimap() {
        return delegate;
    }

    public void clear() {
        delegate.clear();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    public Set<K> keySet() {
        return delegate.keySet();
    }

    public Collection<V> values() {
        return delegate.values();
    }

    public int size() {
        return delegate.size();
    }

    public Collection<Map.Entry<K, V>> entries() {
        return delegate.entries();
    }
}
