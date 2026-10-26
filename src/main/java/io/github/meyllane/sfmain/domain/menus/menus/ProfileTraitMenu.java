package io.github.meyllane.sfmain.domain.menus.menus;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.gui.type.util.Gui;
import com.github.stefvanschie.inventoryframework.pane.OutlinePane;
import com.github.stefvanschie.inventoryframework.pane.Pane;
import com.github.stefvanschie.inventoryframework.pane.PatternPane;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Pattern;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import io.github.meyllane.sfmain.domain.menus.displays.ProfileTraitDisplay;
import io.github.meyllane.sfmain.domain.models.Profile;
import io.github.meyllane.sfmain.domain.models.ProfileTrait;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ProfileTraitMenu {
    private final Profile profile;
    private final Player player;
    private final ProfileMenu previousMenu;

    public ProfileTraitMenu(Profile profile, Player player, ProfileMenu previousMenu) {
        this.profile = profile;
        this.player = player;
        this.previousMenu = previousMenu;
    }

    public Gui buildMenu(Profile profile) {
        ChestGui menu = new ChestGui(5, "Traits de " + profile.getName());

        PatternPane background = new PatternPane(9, 5, Pane.Priority.LOWEST, new Pattern(
                "111111111",
                "100000001",
                "100000001",
                "100000001",
                "111111111"
        ));

        background.bindItem('1', new GuiItem(new ItemStack(Material.BLACK_STAINED_GLASS_PANE), event -> event.setCancelled(true)));

        StaticPane traitsPane = new StaticPane(9, 3);

        List<ProfileTrait> profileTraitList = new ArrayList<>(profile.getProfileTraits());
        for (int i = 0; i <= profileTraitList.size() - 1; i++) {
            traitsPane.addItem(new ProfileTraitDisplay(profileTraitList.get(i)), Slot.fromIndex(i));
        }

        StaticPane backPane = new StaticPane(9, 1);
        ItemStack backButton = new ItemStack(Material.ARROW);
        Component backButtonTitle = Component.text("Retour");

        backButton.editMeta(meta -> meta.displayName(backButtonTitle));

        backPane.addItem(new GuiItem(backButton, event -> previousMenu.open()), Slot.fromIndex(4));

        menu.addPane(Slot.fromXY(0, 0), background);
        menu.addPane(Slot.fromXY(1, 1), traitsPane);
        menu.addPane(Slot.fromXY(0, 4), backPane);

        return menu;
    }

    public void open() {this.buildMenu(this.profile).show(this.player);}
}
