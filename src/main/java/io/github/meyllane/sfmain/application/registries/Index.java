package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.errors.ErrorMessage;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class Index<K, T> {
    private final ConcurrentHashMap<K, T> map = new ConcurrentHashMap<>();
    private final Function<T, K> extractor;

    public Index(Function<T, K> extractor) {
        this.extractor = extractor;
    }

    public void register(T object) {
        K key = this.extractor.apply(object);
        if (map.putIfAbsent(key, object) != null) {
            throw new IllegalArgumentException(String.format(ErrorMessage.get("index.duplicate_key"), key));
        }
    }

    public void remove(T object) {
        K key = this.extractor.apply(object);
        map.remove(key);
    }

    public T get(K key) { return map.get(key);}
}
