package io.github.meyllane.sfmain.domain.menus.displays;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.domain.menus.utils.ButtonUtil;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;


public class ProfileDisplay extends GuiItem {

    public ProfileDisplay(Profile profile) {
        super(ProfileDisplay.build(profile), event -> event.setCancelled(true));
    }

    private static ItemStack build(Profile profile) {
        ItemStack button = new ItemStack(Material.RABBIT_FOOT);

        Component title = Component.text("== Information ==")
                .color(TextColor.fromHexString("#5D74C2"))
                .decoration(TextDecoration.ITALIC, false);

        List<Component> lore = new ArrayList<>();

        lore.add(ButtonUtil.buildComponent("Nom: ", profile.getName()));

        lore.add(ButtonUtil.buildComponent("Âge: ", String.valueOf(profile.getAge())));

        lore.add(ButtonUtil.buildComponent("Espèce: ", profile.getSpeciesElement().getName()));

        button.editMeta(meta -> meta.displayName(title));
        button.lore(lore);

        button.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                CustomModelData.customModelData()
                        .addString("card_blue")
                        .build());

        return button;
    }
}
