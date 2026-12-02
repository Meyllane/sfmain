package io.github.meyllane.sfmain.application.descriptors.custom_items.instances;

import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class CustomItemInstance {
    private final CustomItemTemplate customItemTemplate;
    private final Quality quality;
    private final List<ItemComponentInstance> components = new ArrayList<>();

    public CustomItemInstance(CustomItemTemplate customItemTemplate, Quality quality) {
        this.customItemTemplate = customItemTemplate;
        this.quality = quality;
    }

    public void addComponent(ItemComponentInstance comp) {
        components.add(comp);
    }

    public void save(ItemStack itemStack) {
        components.forEach(component -> component.save(itemStack));
    }
}
