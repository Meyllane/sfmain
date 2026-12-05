package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

public final class Registry<T extends Identifiable> {
    private final ConcurrentHashMap<Integer, T> byID = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Index<?, T>> indexes = new ConcurrentHashMap<>();
    private final String name;

    public Registry(String name) {
        this.name = name;
    }

    public <K> void addIndex(String label, Index<K, T> index) {
        if (indexes.putIfAbsent(label, index) != null) {
            throw new IllegalArgumentException(String.format(
                    ErrorMessage.get("registry.duplicate_index_label"),
                    name, label
            ));
        }
    }

    public void register(T object) {
        if (byID.putIfAbsent(object.getId(), object) != null) {
            throw new IllegalArgumentException(String.format(ErrorMessage.get("registry.duplicate_id_key"), name, object.getId()));
        }
        indexes.values().forEach(index -> index.register(object));
    }

    public T get(Integer id) { return byID.get(id); }

    @SuppressWarnings("unchecked")
    public <K> T get(String key, K indexKey) {
        Index<K, T> index = (Index<K, T>) indexes.get(key);
        if (index == null) {
            throw new IllegalArgumentException("No indexKey " + indexKey + " in " + name);
        }
        return index.get(indexKey);
    }

    public void remove(T object) {
        byID.remove(object.getId());
        indexes.values().forEach(index -> index.remove(object));
    }

    public Collection<T> values() {
        return byID.values();
    }
}
