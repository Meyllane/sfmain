package io.github.meyllane.sfmain.domain.menus.menus;

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.gui.type.util.Gui;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.domain.menus.buttons.ProfileTraitButton;
import io.github.meyllane.sfmain.domain.menus.displays.ProfileDisplay;
import io.github.meyllane.sfmain.domain.menus.displays.ProfileMasteryDisplay;
import org.bukkit.entity.Player;

public class ProfileMenu {
    private final Profile profile;
    private final Player player;

    public ProfileMenu(Profile profile, Player player) {
        this.profile = profile;
        this.player = player;
    }

    private Gui buildMenu(Profile profile) {
        ChestGui menu = new ChestGui(3, "Profile de " + profile.getName());

        StaticPane pane = new StaticPane(9, 1);

        pane.addItem(new ProfileDisplay(profile), Slot.fromIndex(1));
        pane.addItem(new ProfileTraitButton(profile, player, this), Slot.fromIndex(4));
        pane.addItem(new ProfileMasteryDisplay(profile.getProfileMastery()), Slot.fromIndex(7));

        menu.addPane(Slot.fromXY(0, 1), pane);

        return menu;
    }

    public void open() {
        this.buildMenu(this.profile).show(this.player);
    }
}
