package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.ItemComponentTemplateFactory;
import io.github.meyllane.sfmain.application.descriptors.custom_items.NamespaceKeyManager;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.CustomItemInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ItemComponentInstance;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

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
        this.id = Objects.requireNonNull(id, ErrorMessage.get("custom_item_template.null_id"));

        this.shortName = Objects.requireNonNull(shortName, ErrorMessage.get("custom_item_template.null_short_name"));
        if (this.shortName.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("custom_item_template.empty_short_name"));

        this.fullName = Objects.requireNonNull(fullName, ErrorMessage.get("custom_item_template.null_full_name"));
        if (this.fullName.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("custom_item_template.empty_full_name"));

        this.description = Objects.requireNonNull(description, ErrorMessage.get("custom_item_template.null_description"));
        if (this.description.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("custom_item_template.empty_description"));

        this.material = Objects.requireNonNull(material, ErrorMessage.get("custom_item_template.unknown_material"));

        this.texture = Objects.requireNonNull(texture, ErrorMessage.get("custom_item_template.null_texture"));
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

    public ItemStack createItemStack() {
        ItemStack item = new ItemStack(this.material);

        if (!this.texture.isEmpty()) {
            item.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                    CustomModelData.customModelData()
                            .addString(this.texture)
                            .build());
        }

        return item;
    }

    public CustomItemInstance createDefault(InstanceContext context) {
        CustomItemInstance item = new CustomItemInstance(this, context.quality(), createItemStack());

        components.forEach(co -> item.addComponent(co.createDefault(context)));

        item.write();

        return item;
    }

    public CustomItemInstance read(ItemStack itemStack, Quality quality) {
        CustomItemInstance item = new CustomItemInstance(this, quality, itemStack);

        components.forEach(comp -> item.addComponent(comp.read(itemStack)));

        return item;
    }

    public static CustomItemTemplate fromMap(Map<?, ?> config, GlobalRegistry globalRegistry) {
        ItemComponentTemplateFactory factory = new ItemComponentTemplateFactory(globalRegistry);

        String materialName = Objects.requireNonNull((String) config.get("material"), ErrorMessage.get("custom_item_template.null_material"));
        if (materialName.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("custom_item_template.empty_material"));

        CustomItemTemplate template = new CustomItemTemplate(
                (Integer) config.get("ID"),
                (String) config.get("short_name"),
                (String) config.get("full_name"),
                (String) config.get("description"),
                Material.getMaterial(materialName),
                (String) config.get("texture")
        );

        Map<?,?> comps = (Map<?,?>) config.get("components");

        if (comps == null) return template;

        List<?> compKeys = comps.keySet().stream().toList();

        for (int i=0; i<=compKeys.size()-1; i++) {
            if (!(compKeys.get(i) instanceof String key))
                throw new IllegalArgumentException(ErrorMessage.get("custom_item_template.comp.invalid"));

            if (!factory.contains(key))
                throw new IllegalArgumentException(ErrorMessage.get("custom_item_template.comp.unknown"));

            Map<?, ?> compConfig = (Map<?, ?>) comps.get(key);

            template.addItemComponentTemplate(factory.get(key, compConfig));
        }

        return template;
    }

    public static TemplateCandidate fromItemStack(ItemStack itemStack) {
        PersistentDataContainerView pdc = itemStack.getPersistentDataContainer();

        return new TemplateCandidate(
                pdc.get(NamespaceKeyManager.id(), PersistentDataType.INTEGER),
                pdc.get(NamespaceKeyManager.quality(), PersistentDataType.INTEGER)
        );
    }

    public record TemplateCandidate(
            Integer id,
            Integer qualityId
    ) {}

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CustomItemTemplate that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
