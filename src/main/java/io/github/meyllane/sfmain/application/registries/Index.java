package io.github.meyllane.sfmain.application.registries;

import java.util.HashMap;
import java.util.function.Function;

public class Index<K, T> {
    private final HashMap<K, T> map = new HashMap<>();
    private final Function<T, K> extractor;

    public Index(Function<T, K> extractor) {
        this.extractor = extractor;
    }

    public void register(T object) {
        K key = this.extractor.apply(object);
        if (map.putIfAbsent(key, object) != null) {
            throw new IllegalArgumentException("Duplicate index key: " + key);
        }
    }

    public void remove(T object) {
        K key = this.extractor.apply(object);
        map.remove(key);
    }

    public T get(K key) { return map.get(key);}
}
