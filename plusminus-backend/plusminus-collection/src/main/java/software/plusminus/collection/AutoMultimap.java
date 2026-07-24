package software.plusminus.collection;

import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Multimap;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * A {@link Multimap} wrapper that derives each entry's key from its value via a {@code keyExtractor},
 * so callers only supply the value.
 *
 * <p>Thread-safety: this class performs no synchronization of its own. The no-arg-delegate
 * constructor uses a {@link LinkedListMultimap}, which is <em>not</em> thread-safe, so an
 * {@code AutoMultimap} created that way must not be mutated concurrently. Callers that need
 * concurrent access must pass a thread-safe {@link Multimap} into
 * {@link #AutoMultimap(Function, Multimap)} (for example one wrapped with
 * {@code Multimaps.synchronizedMultimap(...)}) and perform their own external synchronization where
 * Guava requires it (such as when iterating). Note also that {@link #asMultimap()} returns the live,
 * mutable delegate: writes made directly through it bypass the {@code keyExtractor} and share the
 * delegate's thread-safety characteristics.
 *
 * @param <K> the key type derived from each value
 * @param <V> the value type stored in the multimap
 */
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
