package io.github.meyllane.sfmain.application.descriptors.custom_items;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public final class CustomItemTemplate implements Identifiable {
    public static final String BY_SHORT_NAME = "shortName";

    private final Integer id;
    private final String shortName;
    private final String fullName;
    private final String description;
    private final Material material;
    private final String texture;
    private final List<ItemComponentTemplate> components = new ArrayList<>();

    public CustomItemTemplate(Integer id, String shortName, String fullName, String description,
                              Material material, String texture) {
        this.id = id;
        this.shortName = shortName;
        this.fullName = fullName;
        this.description = description;
        this.material = material;
        this.texture = texture;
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

    public List<ItemComponentTemplate> getComponents() {
        return components;
    }
}
