package io.github.meyllane.sfmain.application.descriptors.custom_items;

import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ItemComponentInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.ItemComponentTemplate;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.ToolComponentTemplate;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;

import java.util.Map;
import java.util.function.Function;

public final class ItemComponentTemplateFactory {
    private final Map<String, Function<Map<?, ?>, ItemComponentTemplate<? extends ItemComponentInstance>>> registry;

    public ItemComponentTemplateFactory(GlobalRegistry globalRegistry) {
        registry = Map.of(
                "tool", config -> new ToolComponentTemplate(config, globalRegistry)
        );
    }

    public boolean contains(String key) {
        return registry.containsKey(key);
    }

    public ItemComponentTemplate<? extends ItemComponentInstance> get(String name, Map<?, ?> config) {
        Function<Map<?, ?>, ItemComponentTemplate<? extends ItemComponentInstance>> func = registry.get(name);

        if (func == null)
            throw new IllegalArgumentException("Unknown ItemComponentTemplate's name provided");

        return func.apply(config);
    }
}
