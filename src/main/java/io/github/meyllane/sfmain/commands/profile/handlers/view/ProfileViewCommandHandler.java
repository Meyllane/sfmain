package io.github.meyllane.sfmain.commands.profile.handlers.view;

import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.arguments.LiteralArgument;
import dev.jorel.commandapi.executors.CommandArguments;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.commands.arguments.ProfileArgument;
import io.github.meyllane.sfmain.commands.core.CommandHandler;
import io.github.meyllane.sfmain.domain.menus.menus.ProfileMenu;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ProfileViewCommandHandler extends CommandHandler {
    @Override
    public Argument<String> buildBranch() {
        return new LiteralArgument("view")
                .then(
                        new ProfileArgument("profileName").setOptional(true)
                                .executesPlayer(this::execute)
                );
    }

    @Override
    public void handleExecution(Player player, CommandArguments args, JavaPlugin plugin) {
        try {
            Profile profile = args.getByClass("profileName", Profile.class);
            if (profile == null) {
                profile = SFMain.userRegistry.get(player.getUniqueId().toString()).getActiveProfile();
                if (profile == null) {
                    throw new SFException(ErrorMessage.get("profile.view.no_active_profile"));
                }
            }

            new ProfileMenu(profile, player).open();
        } catch (Exception e) {
            this.handleErrors(e, player);
        }
    }
}
