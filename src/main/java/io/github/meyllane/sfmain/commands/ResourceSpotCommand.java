package io.github.meyllane.sfmain.commands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.*;
import dev.jorel.commandapi.executors.CommandArguments;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.managers.ResourceSpotHighlightManager;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ProfileRSInteraction;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import io.github.meyllane.sfmain.utils.PluginMessageHandler;
import io.github.meyllane.sfmain.utils.PluginMessageType;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ResourceSpotCommand {
    private final GlobalRegistry globalRegistry;
    private final Repository<ResourceSpotEntity, ResourceSpot> repository;
    private final BukkitScheduler scheduler;
    private final ResourceSpotHighlightManager highlightManager;

    private final int SCAN_RANGE = 20;
    private final String SCAN_OPTION_AVAILABLE = "available";
    private final String SCAN_OPTION_ALL = "all";

    public ResourceSpotCommand(GlobalRegistry globalRegistry, Repository<ResourceSpotEntity, ResourceSpot> repository, BukkitScheduler scheduler, ResourceSpotHighlightManager highlightManager) {
        this.globalRegistry = globalRegistry;
        this.repository = repository;
        this.scheduler = scheduler;
        this.highlightManager = highlightManager;
    }

    public void register() {
        List<CommandAPICommand> subs = new ArrayList<>();

        subs.add(getCreateCommand());
        subs.add(getDeleteCommand());
        subs.add(getCloneCommand());
        subs.add(getUpdateCommand());
        subs.add(getScanCommand());
        subs.add(getViewCommand());

        new CommandAPICommand("resource_spot")
                .withAliases("rs")
                .withSubcommands(subs.toArray(CommandAPICommand[]::new))
                .register();
    }

    private CommandAPICommand registerModelCommand(
            String label,
            List<Argument<?>> arguments,
            String permission,
            BiFunction<Player, CommandArguments, ResourceSpot> parser,
            Consumer<ResourceSpot> repositoryConsumer
    ) {
        return new CommandAPICommand(label)
                .withArguments(arguments)
                .withPermission(permission)
                .executesPlayer((player, args) -> {
                    try {
                        ResourceSpot resourceSpot = parser.apply(player, args);

                        scheduler.runTaskAsynchronously(SFMain.getPlugin(SFMain.class), () -> {
                            repositoryConsumer.accept(resourceSpot);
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
                });
    }

    private CommandAPICommand getCreateCommand() {
        return registerModelCommand(
                "create",
                List.of(new TextArgument("rsName")),
                "sfmain.resource_spot.create",
                (player, args) -> {
                    Location location = Objects.requireNonNull(player.getTargetBlockExact(10)).getLocation();
                    String rsName = args.getByClassOrDefault("rsName", String.class, "");

                    checkDuplicate(location, rsName);

                    return new ResourceSpot(rsName, location);
                },
                (rs) -> {
                    ResourceSpot rsFinal = repository.create(rs);

                    globalRegistry.get(ResourceSpot.class).register(rsFinal);
                }
        );
    }

    private CommandAPICommand getDeleteCommand() {
        return registerModelCommand(
                "delete",
                List.of(resourceSpotArgument("rsName")),
                "sfmain.resource_spot.delete",
                (player, args) -> getResourceSpot(args),
                (rs) -> {
                    repository.delete(rs);
                    globalRegistry.get(ResourceSpot.class).remove(rs);
                }
        );
    }

    private CommandAPICommand getCloneCommand() {
        return registerModelCommand(
                "clone",
                List.of(resourceSpotArgument("rsName")),
                "sfmain.resource_spot.clone",
                (player, args) -> {
                    ResourceSpot base = getResourceSpot(args);
                    String candidateName = args.getByClassOrDefault("rsName", String.class, "");
                    Location location = Objects.requireNonNull(player.getTargetBlockExact(10)).getLocation();

                    checkDuplicate(location, candidateName);

                    ResourceSpot newSpot = base.clone();
                    newSpot.setName(candidateName);
                    newSpot.setLocation(location);

                    return newSpot;
                },
                (rs) -> {
                    ResourceSpot rsFinal = repository.create(rs);

                    globalRegistry.get(ResourceSpot.class).register(rsFinal);
                }
        );
    }

    private CommandAPICommand getUpdateCommand() {
        CommandAPICommand updateCommand = new CommandAPICommand("update")
                .withArguments(resourceSpotArgument("rsName"));

        updateCommand.withSubcommand(registerModelCommand(
                "name",
                List.of(new TextArgument("newName")),
                "sfmain.resource_spot.update.name",
                (player, args) -> {
                    String newName = args.getByClassOrDefault("newName", String.class, "");
                    ResourceSpot spot = globalRegistry.get(ResourceSpot.class).get(
                            ResourceSpot.BY_NAME,
                            newName
                    );

                    if (spot == null)
                        throw new SFException(ErrorMessage.get("resource_spot.duplicate_name"));

                    spot.setName(newName);
                    return spot;

                },
                repository::update
        ));

        updateCommand.withSubcommand(registerModelCommand(
                "location",
                List.of(),
                "sfmain.resource_spot.update.location",
                (player, args) -> {
                    Location location = Objects.requireNonNull(player.getTargetBlockExact(10)).getLocation();
                    ResourceSpot spot = getResourceSpot(args);

                    if (globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_LOCATION, location) != null)
                        throw new SFException(ErrorMessage.get("resource_spot.duplicate_location"));

                    spot.setLocation(location);
                    return spot;
                },
                repository::update
        ));

        updateCommand.withSubcommand(registerModelCommand(
                "item",
                List.of(customItemTemplateArgument("customItemName")),
                "sfmain.resource_spot.update.custom_item",
                (player, args) -> {
                    ResourceSpot spot = getResourceSpot(args);

                    CustomItemTemplate template = globalRegistry.get(CustomItemTemplate.class).get(
                            CustomItemTemplate.BY_SHORT_NAME,
                            args.getByClassOrDefault("customItemName", String.class, "")
                    );

                    if (template == null)
                        throw new SFException(ErrorMessage.get("registry.custom_item.unknown"));

                    spot.setItemTemplate(template);
                    return spot;
                },
                repository::update
        ));

        updateCommand.withSubcommand(registerModelCommand(
                "max_interaction",
                List.of(new IntegerArgument("maxInteraction")),
                "sfmain.resource_spot.update.max_interaction",
                (player, args) -> {
                    ResourceSpot spot = getResourceSpot(args);
                    int maxInteraction = args.getByClassOrDefault("maxInteraction", Integer.class, 1);

                    if (maxInteraction < 0)
                        throw new SFException(ErrorMessage.get("resource_spot.invalid_max_interaction"));

                    spot.setMaxInteraction(maxInteraction);

                    return spot;
                },
                repository::update
        ));

        updateCommand.withSubcommand(registerModelCommand(
                "quality",
                List.of(qualityArgument("qualityName")),
                "sfmain.resource_spot.update.quality",
                (player, args) -> {
                    ResourceSpot spot = getResourceSpot(args);

                    Quality quality = globalRegistry.get(Quality.class).get(
                            Quality.BY_NAME,
                            args.getByClassOrDefault("qualityName", String.class, "")
                    );

                    if (quality == null)
                        throw new SFException(ErrorMessage.get("quality.unknown"));

                    spot.setQuality(quality);

                    return spot;
                },
                repository::update
        ));

        updateCommand.withSubcommand(registerModelCommand(
                "mastery_specialization",
                List.of(masterySpeArgument("masterySpeName")),
                "sfmain.resource_spot.update.mastery_spe",
                (player, args) -> {
                    ResourceSpot spot = getResourceSpot(args);

                    MasterySpecialization spe = globalRegistry.get(MasterySpecialization.class).get(
                            MasterySpecialization.BY_NAME,
                            args.getByClassOrDefault("masterySpeName", String.class, "")
                    );

                    if (spe == null)
                        throw new SFException(ErrorMessage.get("registry.mastery_spe.unknown"));

                    spot.setMasterySpecialization(spe);
                    return spot;
                },
                repository::update
        ));

        return updateCommand;
    }

    private CommandAPICommand getScanCommand() {
        return new CommandAPICommand("scan")
                .withPermission("sfmain.resource_spot.scan")
                .withArguments(new MultiLiteralArgument("scan_type", SCAN_OPTION_AVAILABLE, SCAN_OPTION_ALL))
                .executesPlayer((player, args) -> {
                    try {
                        Location playerLocation = player.getLocation();

                        Profile profile = globalRegistry.get(User.class)
                                .get(User.BY_MINECRAFT_UUID, player.getUniqueId().toString())
                                .getActiveProfile();

                        if (profile == null)
                            throw new SFException(ErrorMessage.get("profile.view.no_active_profile"));

                        String scanOption = args.getByClassOrDefault("scan_type", String.class, SCAN_OPTION_ALL);

                        Stream<ResourceSpot> rsStream = globalRegistry.get(ResourceSpot.class).values()
                                .stream()
                                .filter(rs -> rs.getLocation().distance(playerLocation) <= SCAN_RANGE);

                        if (scanOption.equals(SCAN_OPTION_AVAILABLE)) {
                            Set<ResourceSpot> playerRs = profile.getProfileRSInteractions().stream()
                                    .filter(prs -> prs.getNbInteraction() < prs.getResourceSpot().getMaxInteraction())
                                    .map(ProfileRSInteraction::getResourceSpot)
                                    .collect(Collectors.toSet());

                            rsStream = rsStream.filter(playerRs::contains);
                        }

                        Set<ResourceSpot> inRange = rsStream.collect(Collectors.toSet());

                        highlightManager.spawnSpotHighlights(player, profile, inRange);

                        player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                                "Points de collecte détectés: " + inRange.size(),
                                PluginMessageType.SUCCESS
                        ));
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
                });
    }

    private CommandAPICommand getViewCommand() {
        return new CommandAPICommand("view")
                .withPermission("sfmain.resource_spot.view")
                .withArguments(resourceSpotArgument("rsName").setOptional(true))
                .executesPlayer((player, args) -> {
                    try {
                        String rsName = args.getByClassOrDefault("rsName", String.class, "");
                        ResourceSpot spot;
                        if (rsName.isEmpty()) {
                            Location playerSight = Objects.requireNonNull(player.getTargetBlockExact(10)).getLocation();
                            spot = globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_LOCATION, playerSight);
                            if (spot == null)
                                throw new SFException(ErrorMessage.get("resource_spot.not_found"));
                        } else {
                            spot = globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_NAME, rsName);
                            if (spot == null)
                                throw new SFException(ErrorMessage.get("resource_spot.unknown_name"));
                        }

                        player.sendMessage(spot.getViewComponent());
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
                });
    }

    private @NonNull ResourceSpot getResourceSpot(CommandArguments args) {
        String rsName = args.getByClassOrDefault("rsName", String.class, "");

        if (rsName.isEmpty())
            throw new SFException(ErrorMessage.get("resource_spot.empty_name"));

        ResourceSpot rs = globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_NAME, rsName);

        if (rs == null)
            throw new SFException(ErrorMessage.get("resource_spot.unknown_name"));

        return rs;
    }

    private void checkDuplicate(Location location, String rsName) {
        if (globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_LOCATION, location) != null)
            throw new SFException(ErrorMessage.get("resource_spot.duplicate_location"));

        if (rsName.isEmpty())
            throw new SFException(ErrorMessage.get("resource_spot.empty_name"));

        if (globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_NAME, rsName) != null)
            throw new SFException(ErrorMessage.get("resource_spot.duplicate_name"));
    }

    private Argument<String> resourceSpotArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                globalRegistry.get(ResourceSpot.class).values().stream()
                        .map(ResourceSpot::getName)
                        .toArray(String[]::new)
        ));
    }

    private Argument<String> customItemTemplateArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                    globalRegistry.get(CustomItemTemplate.class).values().stream()
                            .map(CustomItemTemplate::getShortName)
                            .toArray(String[]::new)
                ));
    }

    private Argument<String> qualityArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                globalRegistry.get(Quality.class).values().stream()
                        .map(Quality::name)
                        .toArray(String[]::new)
        ));
    }

    private Argument<String> masterySpeArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                globalRegistry.get(MasterySpecialization.class).values().stream()
                        .map(MasterySpecialization::name)
                        .toArray(String[]::new)
        ));
    }
}
