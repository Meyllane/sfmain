package io.github.meyllane.sfmain.commands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.*;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.CustomItemInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import io.github.meyllane.sfmain.utils.PluginMessageHandler;
import io.github.meyllane.sfmain.utils.PluginMessageType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;

public final class CustomItemCommand {
    private final GlobalRegistry globalRegistry;

    public CustomItemCommand(GlobalRegistry globalRegistry) {
        this.globalRegistry = globalRegistry;
    }

    public void register() {
        new CommandAPICommand("custom_item")
                .withAliases("ci")
                .withSubcommand(getGiveCommand())
                .register();
    }

    @SuppressWarnings("unchecked")
    public CommandAPICommand getGiveCommand() {
        return new CommandAPICommand("give")
                .withPermission("sfmain.custom_item.give")
                .withArguments(List.of(
                        new EntitySelectorArgument.ManyPlayers("players"),
                        customItemArgument("item"),
                        qualityArgument("quality"),
                        new IntegerArgument("amount").setOptional(true)
                ))
                .executesPlayer((player, args) -> {
                    try {
                        Collection<Player> players = (Collection<Player>) args.get("players");
                        String itemName = args.getByClassOrDefault("item", String.class, "");
                        String qualityName = args.getByClassOrDefault("quality", String.class, "");
                        Integer amount = args.getByClassOrDefault("amount", Integer.class, 1);

                        if (amount <= 0)
                            throw new SFException(ErrorMessage.get("give.amount_negative"));

                        CustomItemTemplate itemTemplate = globalRegistry.get(CustomItemTemplate.class)
                                .get(CustomItemTemplate.BY_SHORT_NAME, itemName);

                        if (itemTemplate == null)
                            throw new SFException(ErrorMessage.get("custom_item.unknown"));

                        Quality quality = globalRegistry.get(Quality.class)
                                .get(Quality.BY_NAME, qualityName);

                        if (quality == null)
                            throw new SFException(ErrorMessage.get("quality.unknown"));

                        CustomItemInstance itemInstance = itemTemplate.createDefault(new InstanceContext(quality));
                        itemInstance.getItemStack().setAmount(1);

                        if (players == null)
                            throw new SFException(ErrorMessage.get("give.null_player"));
                        for (Player p: players) {
                            if (p == null) continue;
                            p.give(itemInstance.getItemStack());
                        }
                    } catch (Exception e) {
                        PluginMessageHandler.handleErrors(player, e);
                    }
                });
    }

    public Argument<String> customItemArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info -> {
            return globalRegistry.get(CustomItemTemplate.class).values().stream()
                    .map(CustomItemTemplate::getShortName)
                    .toArray(String[]::new);
        }));
    }

    public Argument<String> qualityArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info -> {
            return globalRegistry.get(Quality.class).values().stream()
                    .map(Quality::name)
                    .toArray(String[]::new);
        }));
    }
}
