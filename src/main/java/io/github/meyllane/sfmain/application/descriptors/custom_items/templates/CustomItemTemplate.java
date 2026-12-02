package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.CustomItemInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ItemComponentInstance;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CustomItemTemplate implements Identifiable {
    public static final String BY_SHORT_NAME = "shortName";

    private final Integer id;
    private final String shortName;
    private final String fullName;
    private final String description;
    private final Material material;
    private final String texture;
    private final List<ItemComponentTemplate<? extends ItemComponentInstance>> components = new ArrayList<>();

    public CustomItemTemplate(Integer id, String shortName, String fullName, String description,
                              Material material, String texture) {
        this.id = id;
        this.shortName = shortName;
        this.fullName = fullName;
        this.description = description;
        this.material = material;
        this.texture = texture;
    }

    public void addItemComponentTemplate(ItemComponentTemplate<? extends ItemComponentInstance> comp) {
        this.components.add(comp);
    }

    public Integer getId() {
        return id;
    }

    public String getShortName() {
        return shortName;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDescription() {
        return description;
    }

    public Material getMaterial() {
        return material;
    }

    public String getTexture() {
        return texture;
    }

    public List<ItemComponentTemplate<? extends ItemComponentInstance>> getComponents() {
        return components;
    }

    public CustomItemInstance createDefault(InstanceContext context) {
        CustomItemInstance item = new CustomItemInstance(this, context.quality());

        components.forEach(co -> item.addComponent(co.createDefault(context)));

        return item;
    }

    public CustomItemInstance read(ItemStack itemStack, Quality quality) {
        CustomItemInstance item = new CustomItemInstance(this, quality);

        components.forEach(comp -> item.addComponent(comp.read(itemStack)));

        return item;
    }
}
