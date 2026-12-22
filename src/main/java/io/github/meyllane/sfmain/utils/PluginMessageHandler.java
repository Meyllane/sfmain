package io.github.meyllane.sfmain.utils;

import dev.jorel.commandapi.CommandAPIPaper;
import dev.jorel.commandapi.exceptions.WrapperCommandSyntaxException;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;

public final class PluginMessageHandler {
    private static final MiniMessage mm = MiniMessage.miniMessage();
    public static Component getPluginHeaderComponent() {
        return mm.deserialize("<color:white>[</color><gradient:#AAE2FF:#F88CFD>SFMain</gradient><color:white>]</color> ");
    }

    public static Component buildPluginMessageComponent(String message, PluginMessageType type) {
        Component finalMessage = Component.text(message).color(TextColor.fromHexString(type.getColor()));

        return PluginMessageHandler.getPluginHeaderComponent()
                .append(finalMessage);
    }

    public static void handleErrors(Player player, Exception e) throws WrapperCommandSyntaxException {
        String errorMessage;
        if (e instanceof SFException) {
            errorMessage = e.getMessage();
        } else {
            errorMessage = ErrorMessage.get("general.unexpected_error");
        }
        throw CommandAPIPaper.failWithAdventureComponent(PluginMessageHandler.buildPluginMessageComponent(
                errorMessage,
                PluginMessageType.ERROR
        ));
    }
}
