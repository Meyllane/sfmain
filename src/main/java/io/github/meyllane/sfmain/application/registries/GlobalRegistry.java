package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public final class GlobalRegistry {
    private final HashMap<Class<?>, Registry<?>> map = new HashMap<>();

    @NotNull
    @SuppressWarnings("unchecked")
    public <T extends Identifiable> Registry<T> get(Class<T> type) {
        Registry<T> registry = (Registry<T>) map.get(type);
        if (registry == null)
            throw new IllegalArgumentException(String.format(
                    ErrorMessage.get("global_registry.null_registry"),
                    type.getSimpleName()
            ));
        return registry;
    }

    public <T extends Identifiable> void register(Class<T> type, @NotNull Registry<T> registry) {
        if (map.putIfAbsent(type, registry) != null)
            throw new IllegalArgumentException(String.format(
                    ErrorMessage.get("global_registry.duplicate_registry_key"),
                    type.getSimpleName()
            ));
    }
}
