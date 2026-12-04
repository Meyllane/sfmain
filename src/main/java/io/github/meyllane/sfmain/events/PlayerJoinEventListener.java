package io.github.meyllane.sfmain.events;

import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import io.github.meyllane.sfmain.utils.PluginMessageHandler;
import io.github.meyllane.sfmain.utils.PluginMessageType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinEventListener implements Listener {
    private final SFMain plugin;
    private final Registry<User> registry;
    private final Repository<UserEntity, User> repository;

    public PlayerJoinEventListener(SFMain plugin, Registry<User> registry, Repository<UserEntity, User> repository) {
        this.plugin = plugin;
        this.registry = registry;
        this.repository = repository;
    }

    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        //Quickly remove the join message first
        event.joinMessage(null);
        Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
            try {
                User user = registry.get(User.BY_MINECRAFT_UUID, player.getUniqueId().toString());

                if (user == null) {
                    user = repository.create(new User(
                            player.getUniqueId().toString(),
                            player.getName()
                    ));
                    registry.register(user);
                }

                if (!user.getMinecraftName().equals(player.getName())) {
                    user.setMinecraftName(player.getName());
                    repository.update(user);
                }

                User finalUser = user;
                Bukkit.getScheduler().runTask(plugin, () -> {
                    player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                            "Bienvenue sur Sans-Frontière, " + finalUser.getMinecraftName() + " !",
                            PluginMessageType.INFO
                    ));

                    String activeProfileName = finalUser.getActiveProfile() != null ?
                            finalUser.getActiveProfile().getName() :
                            "Aucun";
                    player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                            "Profile actif : " + activeProfileName,
                            PluginMessageType.INFO
                    ));
                });
            } catch (Exception e) {
                Bukkit.getScheduler().runTask(plugin, () -> {
                    player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                            ErrorMessage.get("general.unexpected_error"),
                            PluginMessageType.ERROR
                    ));
                });
            }

        });
    }
}
