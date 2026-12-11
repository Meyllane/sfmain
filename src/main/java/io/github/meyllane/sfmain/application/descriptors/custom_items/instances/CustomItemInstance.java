package io.github.meyllane.sfmain.application.descriptors.custom_items.instances;

import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.NamespaceKeyManager;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class CustomItemInstance {
    private final String DESC_COLOR = "#8FAFBA";

    private final CustomItemTemplate customItemTemplate;
    private final Quality quality;
    private final List<ItemComponentInstance> components = new ArrayList<>();
    private final ItemStack itemStack;

    public CustomItemInstance(CustomItemTemplate customItemTemplate, Quality quality, ItemStack itemStack) {
        this.customItemTemplate = customItemTemplate;
        this.quality = quality;
        this.itemStack = itemStack;
    }

    public List<ItemComponentInstance> getComponents() {
        return components;
    }

    public Quality getQuality() {
        return quality;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void addComponent(ItemComponentInstance comp) {
        components.add(comp);
    }

    public void write() {
        itemStack.editPersistentDataContainer(pdc -> {
            pdc.set(NamespaceKeyManager.id(), PersistentDataType.INTEGER, this.customItemTemplate.getId());
            pdc.set(NamespaceKeyManager.quality(), PersistentDataType.INTEGER, quality.id());
        });

        editItemMeta();

        components.forEach(component -> component.write(itemStack));
    }

    private void editItemMeta() {
        itemStack.editMeta(meta -> {
            meta.displayName(
                    Component.text(customItemTemplate.getFullName())
                            .color(TextColor.fromHexString(quality.hexColor()))
            );
            meta.lore(List.of(
                    Component.text(customItemTemplate.getDescription())
                            .color(TextColor.fromHexString(DESC_COLOR)),
                    Component.text("ID: ").append(Component.text(customItemTemplate.getId())),
                    Component.text("Qualité: ").append(Component.text(quality.name()))
            ));
        });
    }
}
