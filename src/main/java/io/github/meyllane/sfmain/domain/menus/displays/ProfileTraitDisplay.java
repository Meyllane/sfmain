package io.github.meyllane.sfmain.domain.menus.displays;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import io.github.meyllane.sfmain.application.models.ProfileTrait;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ProfileTraitDisplay extends GuiItem {
    static final String TITLE_COLOR = "#5D74C2";
    static final String DESC_COLOR = "#8F8F8F";

    public ProfileTraitDisplay(ProfileTrait trait) {
        super(ProfileTraitDisplay.build(trait), event -> event.setCancelled(true));
    }

    private static ItemStack build(ProfileTrait trait) {
        ItemStack button = new ItemStack(Material.BLUE_WOOL);

        Component title = Component.text(trait.getTrait().getName())
                .color(TextColor.fromHexString(TITLE_COLOR));

        Component spe = Component.text(trait.getSpecialization().isEmpty() ? "Aucune" : "Spécialisation : " + trait.getSpecialization());

        Component desc = Component.text(trait.getTrait().getDescription())
                .color(TextColor.fromHexString(DESC_COLOR));

        button.editMeta(meta -> meta.displayName(title));
        button.lore(List.of(spe, desc));

        return button;
    }
}
