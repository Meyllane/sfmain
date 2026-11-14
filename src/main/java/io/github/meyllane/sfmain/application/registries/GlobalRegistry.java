package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.descriptors.*;
import io.github.meyllane.sfmain.application.descriptors.custom_items.CustomItem;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.models.User;

import java.util.HashMap;
import java.util.Objects;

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
