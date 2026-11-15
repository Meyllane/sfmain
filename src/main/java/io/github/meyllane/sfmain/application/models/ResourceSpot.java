package io.github.meyllane.sfmain.application.models;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.CustomItemTemplate;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Location;
import org.jspecify.annotations.Nullable;

public final class ResourceSpot implements Identifiable, Cloneable {
    public static final String BY_NAME = "name";
    public static final String BY_LOCATION = "location";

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

    public int getInteractionScore(@Nullable CustomItemTemplate customItemTemplate, Profile profile) {
        if (this.masterySpeElement == null) return this.quality.getValue();

        if (!(customItemTemplate instanceof CustomTool tool)) return this.quality.getValue();

        if (!tool.getMasterySpeElement().equals(this.masterySpeElement)
                || !profile.getProfileMastery().getMasterySpecializations().contains(tool.getMasterySpeElement())
        ) return this.quality.getValue();

        return this.quality.getValue() + tool.quality.getValue() + profile.getProfileMastery().getLevel();
    }

    public Component getViewComponent() {
        final String INFO_COLOR = "#8F8F8F";
        final String INCOMPLETE_STATUS_COLOR = "#D45353";
        final String COMPLETE_STATUS_COLOR = "#55D453";

        Component header = Component.text("=== Information " + this.name + " ===").color(TextColor.fromHexString("#7BABDB"));

        Component ID = Component.text("|| ID: ").append(Component.text(this.id).color(TextColor.fromHexString(INFO_COLOR)));

        Component status;

        if (this.quality == null || this.itemBase == null || this.maxInteraction == 0) {
            status = Component.text("Incomplet").color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR));
        } else {
            status = Component.text("Complet").color(TextColor.fromHexString(COMPLETE_STATUS_COLOR));
        }

        Component spotStatus = Component.text("|| Etat: ").append(status);

        Component location = Component.text("|| Coords: ")
                .append(
                        Component.text(this.location.getBlockX() + "/" + this.location.getBlockY() + "/" + this.location.getBlockZ())
                                .color(TextColor.fromHexString(INFO_COLOR))
                );

        Component item = Component.text("|| Item: ");
        if (this.itemBase == null) {
            item = item.append(Component.text("Aucun").color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR)));
        } else {
            item = item.append(Component.text(this.itemBase.name).color(TextColor.fromHexString(INFO_COLOR)));
        }

        Component maxInter = Component.text("|| Max interaction: ");
        if (this.maxInteraction == 0) {
            maxInter = maxInter.append(Component.text(0).color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR)));
        } else {
            maxInter = maxInter.append(Component.text(this.maxInteraction).color(TextColor.fromHexString(INFO_COLOR)));
        }

        Component quality = Component.text("|| Qualité: ");
        if (this.quality == null) {
            quality = quality.append(Component.text("Aucune").color(TextColor.fromHexString(INCOMPLETE_STATUS_COLOR)));
        } else {
            quality = quality.append(Component.text(this.quality.getName()).color(TextColor.fromHexString(INFO_COLOR)));
        }

        Component spe = Component.text("|| Spécialisation: ");
        if (this.masterySpeElement == null) {
            spe = spe.append(Component.text("Aucune").color(TextColor.fromHexString(INFO_COLOR)));
        } else {
            spe = spe.append(Component.text(this.masterySpeElement.name).color(TextColor.fromHexString(INFO_COLOR)));
        }

        return Component.text()
                .append(header)
                .appendNewline()
                .append(ID)
                .appendNewline()
                .append(spotStatus)
                .appendNewline()
                .append(location)
                .appendNewline()
                .append(item)
                .appendNewline()
                .append(maxInter)
                .appendNewline()
                .append(quality)
                .appendNewline()
                .append(spe)
                .build();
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
}
