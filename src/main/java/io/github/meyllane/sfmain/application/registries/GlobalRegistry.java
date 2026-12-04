package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.utils.Identifiable;

import java.util.HashMap;

public final class GlobalRegistry {
    private final HashMap<Class<?>, Registry<?>> map = new HashMap<>();

    @SuppressWarnings("unchecked")
    public <T extends Identifiable> Registry<T> get(Class<T> type) {
        return (Registry<T>) map.get(type);
    }

    public <T extends Identifiable> void register(Class<T> type, Registry<T> registry) {
        map.put(type, registry);
    }
}
