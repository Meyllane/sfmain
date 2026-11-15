package io.github.meyllane.sfmain.commands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import io.github.meyllane.sfmain.utils.PluginMessageHandler;
import io.github.meyllane.sfmain.utils.PluginMessageType;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;

public final class UserCommand {
    private final GlobalRegistry globalRegistry;
    private final BukkitScheduler scheduler;
    private final Repository<UserEntity, User> userRepository;
    private final Server server;

    public UserCommand(GlobalRegistry globalRegistry, BukkitScheduler scheduler, Repository<UserEntity, User> userRepository, Server server) {
        this.globalRegistry = globalRegistry;
        this.scheduler = scheduler;
        this.userRepository = userRepository;
        this.server = server;
    }

    public CommandAPICommand register() {
        return new CommandAPICommand("user")
                .withArguments(userArgument("userName"))
                .withSubcommand(new CommandAPICommand("set_active_profile")
                        .withArguments(profileArgument("profileName"))
                        .withPermission("sfmain.user.set_active_profile")
                        .executesPlayer((player, args) -> {
                            try {
                                User user = globalRegistry.get(User.class).get(
                                        User.BY_MINECRAFT_NAME,
                                        args.getByClassOrDefault("userName", String.class, "")
                                );

                                if (user == null)
                                    throw new SFException(ErrorMessage.get("user.unknown"));

                                Profile profile = globalRegistry.get(Profile.class).get(
                                        Profile.BY_NAME,
                                        args.getByClassOrDefault("profileName", String.class, "")
                                );

                                if (profile == null)
                                    throw new SFException(ErrorMessage.get("profile.unknown"));

                                user.setActiveProfile(profile);

                                Player userPlayer = server.getPlayer(user.getMinecraftUUID());

                                if (userPlayer != null)
                                    userPlayer.displayName(Component.text(profile.getName()));

                                scheduler.runTaskAsynchronously(SFMain.getPlugin(SFMain.class), () -> {
                                    userRepository.update(user);
                                    scheduler.runTask(SFMain.getPlugin(SFMain.class), () -> {
                                        player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                                                "L'opération a bien été exécuté.",
                                                PluginMessageType.SUCCESS
                                        ));
                                    });
                                });
                            } catch (Exception e) {
                                String errorMessage;
                                if (e instanceof SFException) {
                                    errorMessage = e.getMessage();
                                } else {
                                    errorMessage = ErrorMessage.get("general.unexpected_error");
                                }
                                player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                                        errorMessage,
                                        PluginMessageType.ERROR
                                ));
                            }
                        })
                );

    }

    private Argument<String> userArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                    globalRegistry.get(User.class).values().stream()
                            .map(User::getMinecraftName)
                            .toArray(String[]::new)
                ));
    }

    private Argument<String> profileArgument(String nodeName) {
        return new StringArgument(nodeName)
                .replaceSuggestions(ArgumentSuggestions.strings(info ->
                        globalRegistry.get(Profile.class).values().stream()
                                .map(Profile::getName)
                                .toArray(String[]::new)
                ));
    }
}
