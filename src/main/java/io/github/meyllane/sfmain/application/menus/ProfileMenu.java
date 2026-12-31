package io.github.meyllane.sfmain.application.menus;

import io.github.meyllane.sfmain.application.models.Profile;
import me.devnatan.inventoryframework.View;
import me.devnatan.inventoryframework.context.OpenContext;
import me.devnatan.inventoryframework.context.RenderContext;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class ProfileMenu extends View {
    private final Profile profile;

    public ProfileMenu(Profile profile) {
        this.profile = profile;
    }

    @Override
    public void onOpen(@NonNull OpenContext open) {
        open.modifyConfig()
                .title("Profile de " + profile.getName())
                .size(3)
                .cancelOnClick()
                .layout("  1 2 3  ");
    }

    @Override
    public void onFirstRender(@NonNull RenderContext render) {
        render.layoutSlot('1', getProfileInfoIS());
        render.layoutSlot('2', getTraitsIS());
    }

    private ItemStack getProfileInfoIS() {
        ItemStack item = new ItemStack(Material.EMERALD);

        item.editMeta(meta -> meta.displayName(Component.text("=== Profile ===")))

        List<String> desc = new ArrayList<>();
        desc.add("Nom: " + profile.getName());
        desc.add("Âge: " + profile.getAge());
        desc.add("Espèce: " + profile.getSpecies().name());

        item.lore(desc.stream()
                .map(Component::text)
                .toList()
        );

        return item;
    }

    private ItemStack getTraitsIS() {
        ItemStack item = new ItemStack(Material.APPLE);
        item.editMeta(meta -> meta.displayName(Component.text("=== Traits ===")));

        return item;
    }
}
