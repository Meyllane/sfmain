package io.github.meyllane.sfmain.domain.menus.displays;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import io.github.meyllane.sfmain.domain.elements.Element;
import io.github.meyllane.sfmain.domain.models.ProfileMastery;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProfileMasteryDisplay extends GuiItem {

    public ProfileMasteryDisplay(ProfileMastery mastery) {
        super(ProfileMasteryDisplay.build(mastery), event -> event.setCancelled(true));
    }

    private static ItemStack build(ProfileMastery mastery) {
        ItemStack button = new ItemStack(Material.RABBIT_FOOT);

        Component title = Component.text(mastery.getMasteryElement().getName());

        String speString = mastery.getMasterySpecializations().stream().map(Element::getName).collect(Collectors.joining(", "));
        if (speString.isEmpty()) speString = "Aucune";

        Component speComponent = Component.text("Specialisation(s): " + speString);

        button.editMeta(meta -> meta.displayName(title));
        button.lore(List.of(speComponent));

        button.setData(DataComponentTypes.CUSTOM_MODEL_DATA,
                CustomModelData.customModelData()
                        .addString("card_red")
                        .build());

        return button;
    }
}
