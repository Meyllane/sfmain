package io.github.meyllane.sfmain.domain.menus.buttons;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.domain.menus.menus.ProfileMenu;
import io.github.meyllane.sfmain.domain.menus.menus.ProfileTraitMenu;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ProfileTraitButton extends GuiItem {
    public ProfileTraitButton(Profile profile, Player player, ProfileMenu previousMenu) {
        super(ProfileTraitButton.build(), event -> {
            if (event.getWhoClicked().hasPermission("sfmain.profile.view.traits.other")) {
                new ProfileTraitMenu(profile, player, previousMenu).open();
            }
            event.setCancelled(true);
        });
    }

    private static ItemStack build() {
        ItemStack button = new ItemStack(Material.RABBIT_FOOT);

        Component title = Component.text("== Traits ==")
                .color(TextColor.fromHexString("#5D74C2"))
                .decoration(TextDecoration.ITALIC, false);

        Component subText = Component.text("Cliquez pour accéder à la liste des Traits.")
                .color(TextColor.fromHexString("#8F8F8F"))
                .decoration(TextDecoration.ITALIC, false);

        button.editMeta((meta) -> meta.displayName(title));
        button.lore(List.of(subText));

        button.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                CustomModelData.customModelData()
                        .addString("card_white")
                        .build());

        return button;
    }
}
