package io.github.meyllane.sfmain.application.descriptors.custom_items;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class NamespaceKeyManager {
    private static NamespacedKey id;
    private static NamespacedKey quality;

    private NamespaceKeyManager() {}

    public static void init(JavaPlugin plugin) {
        id = new NamespacedKey(plugin, "id");
        quality = new NamespacedKey(plugin, "quality");
    }

    public static NamespacedKey id() {
        return id;
    }

    public static NamespacedKey quality() {
        return quality;
    }
}
