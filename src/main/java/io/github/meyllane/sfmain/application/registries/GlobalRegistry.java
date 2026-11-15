package io.github.meyllane.sfmain.application.registries;

import java.util.HashMap;

public final class GlobalRegistry {
    private final HashMap<Class<?>, Registry<?>> map = new HashMap<>();

    @SuppressWarnings("unchecked")
    public <T> Registry<T> get(Class<T> type) {
        return (Registry<T>) map.get(type);
    }

    public <T> void register(Class<T> type, Registry<T> registry) {
        map.put(type, registry);
    }
}
