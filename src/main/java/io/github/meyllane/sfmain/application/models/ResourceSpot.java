package io.github.meyllane.sfmain.application.models;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.CustomItemInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ItemComponentInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ToolComponentInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Location;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ResourceSpot implements Identifiable, Cloneable {
    public static final String BY_NAME = "name";
    public static final String BY_LOCATION = "location";

    private final String INFO_COLOR = "#8F8F8F";
    private final String INCOMPLETE_STATUS_COLOR = "#D45353";
    private final String COMPLETE_STATUS_COLOR = "#55D453";

    private Integer id;
    private String name;
    private Location location;
    private CustomItemTemplate itemTemplate;
    private int maxInteraction;
    private Quality quality;
    private MasterySpecialization masterySpecialization;

    public ResourceSpot(Integer id, String name, Location location, CustomItemTemplate itemTemplate, int maxInteraction,
                        Quality quality, MasterySpecialization masterySpecialization
    ) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.itemTemplate = itemTemplate;
        this.maxInteraction = maxInteraction;
        this.quality = quality;
        this.masterySpecialization = masterySpecialization;
    }

    public ResourceSpot(String name, Location location) {
        this.name = name;
        this.location = location;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public CustomItemTemplate getItemTemplate() {
        return itemTemplate;
    }

    public void setItemTemplate(CustomItemTemplate itemTemplate) {
        this.itemTemplate = itemTemplate;
    }

    public int getMaxInteraction() {
        return maxInteraction;
    }

    public void setMaxInteraction(int maxInteraction) {
        this.maxInteraction = maxInteraction;
    }

    public Quality getQuality() {
        return quality;
    }

    public void setQuality(Quality quality) {
        this.quality = quality;
    }

    public MasterySpecialization getMasterySpecialization() {
        return masterySpecialization;
    }

    public void setMasterySpecialization(MasterySpecialization masterySpecialization) {
        this.masterySpecialization = masterySpecialization;
    }

    public boolean isSetup() {
        return this.itemTemplate != null && this.maxInteraction > 0 && this.quality != null;
    }

    public int getInteractionScore(@Nullable CustomItemInstance itemInstance, Profile profile) {
        if (this.masterySpecialization == null)
            return this.quality.value();

        Optional<ToolComponentInstance> toolComponentInstance = itemInstance.getComponents().stream()
                .filter(c -> c instanceof ToolComponentInstance)
                .map(ToolComponentInstance.class::cast)
                .findFirst();

        if (toolComponentInstance.isEmpty()) return this.quality.value();

        if (!this.masterySpecialization.equals(toolComponentInstance.get().getMasterySpecialization()) ||
            !profile.getProfileMastery().getMasterySpecializations().contains(toolComponentInstance.get().getMasterySpecialization())
        ) return this.quality.value();

        return this.quality.value() + itemInstance.getQuality().value() + profile.getProfileMastery().getLevel();
    }

    private Component getLocationComponent() {
        return Component.text(this.location.getBlockX() + "/" + this.location.getBlockY() + "/" + this.location.getBlockZ())
                .color(TextColor.fromHexString(INFO_COLOR));
    }

    public Component getViewComponent() {
        List<Component> comps = new ArrayList<>();

        comps.add(Component.text("=== Information " + this.name + " ===").color(TextColor.fromHexString("#7BABDB")));
        comps.add(Component.text("|| ID: ").append(Component.text(this.id).color(TextColor.fromHexString(INFO_COLOR))));
        comps.add(getStatusComponent());

        comps.add(Component.text("|| Coords: ").append(getLocationComponent()));
        comps.add(getCustomItemTemplateComponent());
        comps.add(getMaxInterComponent());
        comps.add(getQualityComponent());
        comps.add(getSpeComponent());

        TextComponent.Builder viewBuilder = Component.text();

        for (Component c : comps) {
            viewBuilder.append(c);
        }

        return viewBuilder.build();
    }

    private @NonNull Component getSpeComponent() {
        Component spe = Component.text("|| Spécialisation: ");
        if (this.masterySpecialization == null) {
            spe = spe.append(Component.text("Aucune").color(TextColor.fromHexString(INFO_COLOR)));
        } else {
            spe = spe.append(Component.text(this.masterySpecialization.name()).color(TextColor.fromHexString(INFO_COLOR)));
        }
        return spe;
    }

    private @NonNull Component getQualityComponent() {
        Component quality = Component.text("|| Qualité: ");
        if (this.quality == null) {
            quality = quality.append(Component.text("Aucune").color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR)));
        } else {
            quality = quality.append(Component.text(this.quality.name()).color(TextColor.fromHexString(INFO_COLOR)));
        }
        return quality;
    }

    private @NonNull Component getMaxInterComponent() {
        Component maxInter = Component.text("|| Max interaction: ");
        if (this.maxInteraction == 0) {
            maxInter = maxInter.append(Component.text(0).color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR)));
        } else {
            maxInter = maxInter.append(Component.text(this.maxInteraction).color(TextColor.fromHexString(INFO_COLOR)));
        }
        return maxInter;
    }

    private @NonNull Component getCustomItemTemplateComponent() {
        Component item = Component.text("|| Item: ");
        if (this.itemTemplate == null) {
            item = item.append(Component.text("Aucun").color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR)));
        } else {
            item = item.append(Component.text(this.itemTemplate.getFullName()).color(TextColor.fromHexString(INFO_COLOR)));
        }
        return item;
    }

    private @NonNull Component getStatusComponent() {
        Component status;

        if (!this.isSetup()) {
            status = Component.text("Incomplet").color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR));
        } else {
            status = Component.text("Complet").color(TextColor.fromHexString(COMPLETE_STATUS_COLOR));
        }
        return Component.text("|| Etat: ").append(status);
    }

    @Override
    public ResourceSpot clone() {
        ResourceSpot c = new ResourceSpot(this.name, this.location);
        c.itemTemplate = this.itemTemplate;
        c.masterySpecialization = this.masterySpecialization;
        c.quality = this.quality;
        c.maxInteraction = this.maxInteraction;
        return c;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ResourceSpot that = (ResourceSpot) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
