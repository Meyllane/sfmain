package io.github.meyllane.sfmain.application.commands;


import dev.jorel.commandapi.AbstractArgumentTree;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.CommandTree;
import dev.jorel.commandapi.arguments.*;
import dev.jorel.commandapi.executors.CommandArguments;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Species;
import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ProfileMastery;
import io.github.meyllane.sfmain.application.models.ProfileTrait;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import io.github.meyllane.sfmain.utils.PluginMessageHandler;
import io.github.meyllane.sfmain.utils.PluginMessageType;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitScheduler;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class ProfileCommand {
    private final GlobalRegistry globalRegistry;
    private final Map<Class<?>, Repository<?, ?>> repositoryMap;
    private final BukkitScheduler scheduler;
    private final SFMain plugin;
    private final Repository<ProfileEntity, Profile> profileRepository;

    public ProfileCommand(GlobalRegistry globalRegistry, Map<Class<?>, Repository<?, ?>>  repositoryMap, BukkitScheduler scheduler, SFMain plugin) {
        this.globalRegistry = globalRegistry;
        this.repositoryMap = repositoryMap;
        this.scheduler = scheduler;
        this.plugin = plugin;
        this.profileRepository = (Repository<ProfileEntity, Profile>) repositoryMap.get(Profile.class);
    }

    public CommandAPICommand registerCommandold(
            String label,
            List<Argument<?>> arguments,
            String permission,
            Function<CommandArguments, Profile> parser,
            Consumer<Profile> repositoryConsumer
    ) {
        return new CommandAPICommand(label)
                .withArguments(arguments)
                .withPermission(permission)
                .executesPlayer((player, args) -> {
                    try {
                        Profile profile = parser.apply(args);

                        scheduler.runTaskAsynchronously(this.plugin, () -> {
                            repositoryConsumer.accept(profile);
                            scheduler.runTask(this.plugin, () -> {
                                player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                                        "L'opération a bien été exécuté.",
                                        PluginMessageType.SUCCESS
                                ));
                            });
                        });
                    } catch (Exception e) {
                        PluginMessageHandler.handleErrors(player, e);
                    }
                });
    }

    public Argument<String> registerCommand(
            String label,
            List<Argument<?>> arguments,
            String permission,
            Function<CommandArguments, Profile> parser,
            Consumer<Profile> repositoryConsumer
    ) {
        Argument<?> last = arguments.getLast();
        last.executesPlayer((player, args) -> {
            try {
                Profile profile = parser.apply(args);

                scheduler.runTaskAsynchronously(this.plugin, () -> {
                    repositoryConsumer.accept(profile);
                    scheduler.runTask(this.plugin, () -> {
                        player.sendMessage(PluginMessageHandler.buildPluginMessageComponent(
                                "L'opération a bien été exécuté.",
                                PluginMessageType.SUCCESS
                        ));
                    });
                });
            } catch (Exception e) {
                PluginMessageHandler.handleErrors(player, e);
            }
        });

        return new LiteralArgument(label)
                .withPermission(permission)
                .thenNested(arguments.toArray(new Argument<?>[0]));
    }

    public void register() {
        CommandTree tree = new CommandTree("profile")
                .then(getCreateCommand())
                .then(getUpdateCommands())
                .then(getDeleteCommand());

        getLinkCommands().forEach(tree::then);

        tree.register();
    }

    private Argument<String> getCreateCommand() {
        return registerCommand(
                "create",
                List.of(new TextArgument("profileName"), speciesArgument("speciesName")),
                "sfmain.profile.create",
                (args) -> {
                    String profileName = args.getByClassOrDefault("profileName", String.class, "");

                    if (profileName.isEmpty())
                        throw new SFException(ErrorMessage.get("profile.empty_profile_name"));

                    if (globalRegistry.get(Profile.class).get(Profile.BY_NAME, profileName) != null)
                        throw new SFException(ErrorMessage.get("profile.profile_name_already_taken"));

                    Species species = globalRegistry.get(Species.class).get(
                            Species.BY_NAME,
                            args.getByClassOrDefault("speciesName", String.class, "")
                    );

                    if (species == null)
                        throw new SFException(ErrorMessage.get("species.registry.unknown"));

                    return new Profile(profileName, species);
                },
                (profile) -> {
                    Profile finalProfile = profileRepository.create(profile);

                    globalRegistry.get(Profile.class).register(finalProfile);
                }
        );
    }

    @SuppressWarnings("unchecked")
    private Argument<String> getDeleteCommand() {
        return registerCommand(
                "delete",
                List.of(profileArgument("profileName")),
                "sfmain.profile.delete",
                this::getProfile,
                (profile) -> {
                    List<User> users = globalRegistry.get(User.class).values()
                            .stream()
                            .filter(user -> user.getActiveProfile() == profile)
                            .peek(user -> user.setActiveProfile(null))
                            .toList();

                    Repository<UserEntity, User> userRepo = (Repository<UserEntity, User>) repositoryMap.get(User.class);
                    users.forEach(userRepo::update);

                    profileRepository.delete(profile);
                    globalRegistry.get(Profile.class).remove(profile);
                }
        );
    }

    private List<Argument<String>> getLinkCommands() {
        List<Argument<String>> commands = new ArrayList<>();

        commands.add(registerCommand(
                "link",
                List.of(profileArgument("profileName"), userArgument("userName")),
                "sfmain.profile.link",
                (args) -> {
                    Profile profile = getProfile(args);
                    User user = globalRegistry.get(User.class).get(
                            User.BY_MINECRAFT_NAME,
                            args.getByClassOrDefault("userName", String.class, "")
                    );

                    if (user == null)
                        throw new SFException(ErrorMessage.get("user.unknown"));

                    if (profile.getUser() == user)
                        throw new SFException(ErrorMessage.get("user.duplicate_profile"));

                    profile.setUser(user);
                    user.addProfile(profile);

                    return profile;
                },
                profileRepository::update
        ));

        commands.add(registerCommand(
                "unlink",
                List.of(profileArgument("profileName"), userArgument("userName")),
                "sfmain.profile.unlink",
                (args) -> {
                    Profile profile = getProfile(args);
                    User user = globalRegistry.get(User.class).get(
                            User.BY_MINECRAFT_NAME,
                            args.getByClassOrDefault("userName", String.class, "")
                    );

                    if (user == null)
                        throw new SFException(ErrorMessage.get("user.unknown"));

                    if (profile.getUser() != user)
                        throw new SFException(ErrorMessage.get("user.missing_profile"));

                    profile.setUser(null);
                    user.removeProfile(profile);

                    return profile;
                },
                profileRepository::update
        ));

        return commands;
    }

    private Argument<String> getUpdateCommands() {
        Argument<String> updateCommand = new LiteralArgument("update")
                .then(profileArgument("profileName"));

        List<Argument<String>> subs = new ArrayList<>();

        subs.add(registerCommand(
                "age",
                List.of(new LiteralArgument("age"), new IntegerArgument("ageValue")),
                "sfmain.profile.update.age",
                (args) -> {
                    Profile profile = getProfile(args);

                    Integer age = args.getByClassOrDefault("ageValue", Integer.class, 0);

                    profile.setAge(age);
                    return profile;
                },
                profileRepository::update
        ));

        subs.add(registerCommand(
                "name",
                List.of(new TextArgument("profileNewName")),
                "sfmain.profile.update.name",
                (args) -> {
                    Profile profile = getProfile(args);
                    String newName = args.getByClassOrDefault("profileNewName", String.class, "");

                    if (newName.isEmpty())
                        throw new SFException(ErrorMessage.get("profile.empty_profile_name"));

                    if (globalRegistry.get(Profile.class).get(Profile.BY_NAME, newName) != null)
                        throw new SFException(ErrorMessage.get("profile.profile_name_already_taken"));

                    profile.setName(newName);
                    globalRegistry.get(Profile.class).remove(profile);
                    globalRegistry.get(Profile.class).register(profile);
                    return profile;
                },
                profileRepository::update
        ));

        subs.add(registerCommand(
                "species",
                List.of(speciesArgument("speciesName")),
                "sfmain.profile.update.species",
                (args) -> {
                    Profile profile = getProfile(args);

                    Species species = globalRegistry.get(Species.class).get(
                            Species.BY_NAME,
                            args.getByClassOrDefault("speciesName", String.class, "")
                    );

                    if (species == null)
                        throw new SFException(ErrorMessage.get("species.registry.unknown"));

                    profile.setSpecies(species);
                    return profile;
                },
                profileRepository::update
        ));

        subs.add(registerCommand(
                "mastery",
                List.of(mastryArgument("masteryName"), new IntegerArgument("level").setOptional(true)),
                "sfmain.profile.update.mastery",
                (args) -> {
                    Profile profile = getProfile(args);

                    Mastery mastery = globalRegistry.get(Mastery.class).get(
                            Mastery.BY_NAME,
                            args.getByClassOrDefault("masteryName", String.class, "")
                    );

                    Integer level = args.getByClassOrDefault("level", Integer.class, 1);

                    if (mastery == null)
                        throw new SFException(ErrorMessage.get("registry.mastery.unknown"));

                    profile.setProfileMastery(new ProfileMastery(mastery, level));

                    return profile;
                },
                profileRepository::update
        ));

        subs.add(new LiteralArgument("trait")
                .then(registerCommand(
                        "remove",
                        List.of(traitArgument("traitName", "remove")),
                        "sfmain.profile.update.remove.trait",
                        (args) -> {
                            Profile profile = getProfile(args);
                            Trait targetedTrait = globalRegistry.get(Trait.class).get(
                                    Trait.BY_NAME,
                                    args.getByClassOrDefault("traitName", String.class, "")
                                    );

                            if (targetedTrait == null)
                                throw new SFException(ErrorMessage.get("registry.traitId.unknown"));

                            Set<ProfileTrait> profileTraits = profile.getProfileTraits().stream()
                                    .filter(pt -> pt.getTrait() != targetedTrait)
                                    .collect(Collectors.toSet());

                            profile.setProfileTraits(profileTraits);
                            return profile;
                        },
                        profileRepository::update
                ))
                .then(registerCommand(
                        "add",
                        List.of(traitArgument("traitName", "add"), new TextArgument("specialization")),
                        "sfmain.profile.update.add.trait",
                        (args) -> {
                            Profile profile = getProfile(args);
                            Trait targetedTrait = globalRegistry.get(Trait.class).get(
                                    Trait.BY_NAME,
                                    args.getByClassOrDefault("traitName", String.class, "")
                            );

                            String specialization = args.getByClassOrDefault("specialization", String.class, "");

                            if (targetedTrait == null)
                                throw new SFException(ErrorMessage.get("registry.traitId.unknown"));

                            Set<Trait> profileTraits = profile.getProfileTraits().stream()
                                    .map(ProfileTrait::getTrait)
                                    .collect(Collectors.toSet());

                            if (profileTraits.contains(targetedTrait))
                                throw new SFException(ErrorMessage.get("profile.duplicate_trait"));

                            profile.addProfileTrait(new ProfileTrait(targetedTrait, specialization));
                            return profile;
                        },
                        profileRepository::update
                ))
        );

        subs.add(new LiteralArgument("mastery_spe")
                .then(registerCommand(
                        "add",
                        List.of(masterySpeArgument("masterySpeName", "add")),
                        "sfmain.profile.update.add.mastery_spe",
                        (args) ->{
                            Profile profile = getProfile(args);

                            MasterySpecialization masterySpecialization = globalRegistry.get(MasterySpecialization.class).get(
                                    MasterySpecialization.BY_NAME,
                                    args.getByClassOrDefault("masterySpeName", String.class, "")
                            );

                            if (masterySpecialization == null)
                                throw new SFException(ErrorMessage.get("mastery_spe.registry.unknown"));

                            if (!profile.getProfileMastery().getMastery().getSpecializations().contains(masterySpecialization))
                                throw new SFException(ErrorMessage.get("profile.mastery_and_spe_incompatibility"));

                            if (profile.getProfileMastery().getMasterySpecializations().contains(masterySpecialization))
                                throw new SFException(ErrorMessage.get("profile.mastery_spe.duplicate"));

                            profile.getProfileMastery().getMasterySpecializations().add(masterySpecialization);

                            return profile;
                        },
                        profileRepository::update
                ))
                .then(registerCommand(
                        "remove",
                        List.of(masterySpeArgument("masterySpeName", "remove")),
                        "sfmain.profile.update.remove.mastery_spe",
                        (args) -> {
                            Profile profile = getProfile(args);

                            MasterySpecialization masterySpecialization = globalRegistry.get(MasterySpecialization.class).get(
                                    MasterySpecialization.BY_NAME,
                                    args.getByClassOrDefault("masterySpeName", String.class, "")
                            );

                            if (masterySpecialization == null)
                                throw new SFException(ErrorMessage.get("mastery_spe.registry.unknown"));

                            if (!profile.getProfileMastery().getMasterySpecializations().contains(masterySpecialization))
                                throw new SFException(ErrorMessage.get("profile.missing_spe"));

                            profile.getProfileMastery().getMasterySpecializations().remove(masterySpecialization);

                            return profile;
                        },
                        profileRepository::update
                ))
        );

        subs.forEach(updateCommand::then);

        return updateCommand;
    }

    private Argument<String> speciesArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                globalRegistry.get(Species.class).values().stream()
                        .map(Species::name)
                        .toArray(String[]::new)
                ));
    }

    private Argument<String> mastryArgument(String nodeName) {
        return new StringArgument(nodeName).replaceSuggestions(ArgumentSuggestions.strings(info ->
                globalRegistry.get(Mastery.class).values().stream()
                        .map(Mastery::getName)
                        .toArray(String[]::new)
                ));
    }

    private @NonNull Profile getProfile(CommandArguments args) {
        String profileName = args.getByClassOrDefault("profileName", String.class, "");
        if (profileName.isEmpty())
            throw new SFException(ErrorMessage.get("profile.empty_profile_name"));

        Profile profile = globalRegistry.get(Profile.class).get(Profile.BY_NAME, profileName);

        if (profile == null)
            throw new SFException(ErrorMessage.get("profile.unknown"));
        return profile;
    }

    private Argument<String> traitArgument(String nodeName, String operation) {
        Argument<String> traitArgument = new StringArgument(nodeName);

        if (operation.equals("add")) {
            traitArgument.replaceSuggestions(ArgumentSuggestions.strings(info -> {
                Profile profile = getProfile(info.previousArgs());
                Set<Trait> profileTraits = profile.getProfileTraits().stream()
                        .map(ProfileTrait::getTrait)
                        .collect(Collectors.toSet());
                return globalRegistry.get(Trait.class).values().stream()
                        .filter(t -> !profileTraits.contains(t))
                        .map(Trait::getName)
                        .toArray(String[]::new);
            }));
        } else {
            traitArgument.replaceSuggestions(ArgumentSuggestions.strings(info -> {
                Profile profile = getProfile(info.previousArgs());
                return profile.getProfileTraitsName().toArray(new String[0]);
            }));
        }

        return traitArgument;
    }

    private Argument<String> masterySpeArgument(String nodeName, String operation) {
        Argument<String> argument = new StringArgument(nodeName);
        if (operation.equals("add")) {
            argument.replaceSuggestions(ArgumentSuggestions.strings(info -> {
                Profile profile = getProfile(info.previousArgs());

                return globalRegistry.get(MasterySpecialization.class).values()
                        .stream()
                        .filter(spe ->
                                profile.getProfileMastery().getMastery().getSpecializations().contains(spe)
                                        && !profile.getProfileMastery().getMasterySpecializations().contains(spe))
                        .map(MasterySpecialization::name)
                        .toArray(String[]::new);
            }));
        }
        else {
            argument.replaceSuggestions(ArgumentSuggestions.strings(info -> {
                Profile profile = getProfile(info.previousArgs());

                return profile.getProfileMastery().getMasterySpecializations().stream()
                        .map(MasterySpecialization::name)
                        .toArray(String[]::new);
            }));
        }

        return argument;
    }

    private Argument<String> profileArgument(String nodeName) {
        return new StringArgument(nodeName)
                .replaceSuggestions(ArgumentSuggestions.strings(info ->
                        globalRegistry.get(Profile.class).values().stream()
                                .map(Profile::getName)
                                .toArray(String[]::new)
                ));
    }

    private Argument<String> userArgument(String nodeName) {
        return new StringArgument(nodeName)
                .replaceSuggestions(ArgumentSuggestions.strings(info ->
                        globalRegistry.get(User.class).values().stream()
                                .map(User::getMinecraftName)
                                .toArray(String[]::new)
                        ));
    }
}
