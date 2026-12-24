package io.github.meyllane.sfmain.application.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Species;
import io.github.meyllane.sfmain.application.mappers.ProfileMapper;
import io.github.meyllane.sfmain.application.mappers.UserMapper;
import io.github.meyllane.sfmain.application.models.*;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.*;
import org.bukkit.World;
import org.hibernate.SessionFactory;
import org.hibernate.sql.Update;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import static dev.jorel.commandapi.CommandAPITestUtilities.*;

class ProfileCommandTest {

    ServerMock server;
    TestSFMain plugin;
    World world;
    PlayerMock player;
    SessionFactory sessionFactory;
    ProfileMapper profileMapper;
    UserMapper userMapper;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        world = server.addSimpleWorld("testWorld");
        player = new PlayerMock(server, "mockPlayer", UUID.randomUUID());

        sessionFactory = plugin.getSessionFactory();

        profileMapper = new ProfileMapper(plugin.getGlobalRegistry());
        userMapper = new UserMapper(plugin.getGlobalRegistry().get(Profile.class));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Creates a new Profile")
    void create() {
        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();
        player.setOp(true);

        assertCommandSucceedsWithArguments(player, "profile create newProfile Humain", "newProfile", "Humain");
        server.getScheduler().waitAsyncTasksFinished();

        Profile fromRegistry = plugin.getGlobalRegistry().get(Profile.class).get(1);
        Profile fromDB = sessionFactory.fromTransaction(session -> profileMapper.toModel(session.find(ProfileEntity.class, 1)));

        assertThat(fromRegistry)
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(fromDB);

        assertThat(fromRegistry.getName()).isEqualTo("newProfile");
        assertThat(fromRegistry.getSpecies()).isEqualTo(plugin.getGlobalRegistry().get(Species.class).get(1));
    }

    @Test
    @DisplayName("Correctly deletes a Profile and updates the associated User")
    void delete() {
        Profile profile = getProfile("baseProfile");
        User user = getUser(player, profile);

        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();

        player.setOp(true);

        assertCommandSucceeds(player, "profile delete baseProfile");
        server.getScheduler().waitAsyncTasksFinished();

        ProfileEntity profileEntity = sessionFactory.fromTransaction(session -> session.find(ProfileEntity.class, 1));
        User fromDB = sessionFactory.fromTransaction(session -> userMapper.toModel(session.find(UserEntity.class, 1)));

        assertThat(profileEntity).isNull();
        assertThat(plugin.getGlobalRegistry().get(Profile.class).get(1)).isNull();
        assertThat(user.getActiveProfile()).isNull();
        assertThat(user)
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(fromDB);
    }

    @Test
    @DisplayName("Correctly links a Profile to an User")
    void linkProfile() {
        Profile profile = getProfile("baseProfile");
        User user = getUser(player, profile);

        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();
        player.setOp(true);

        assertCommandSucceeds(player, "profile link baseProfile mockPlayer");
        server.getScheduler().waitAsyncTasksFinished();

        assertThat(profile.getUser())
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(user);

        List<Integer> profileIds = sessionFactory.fromTransaction(session -> {
            UserEntity entity = session.find(UserEntity.class, 1);
            return entity.getProfiles().stream()
                    .map(ProfileEntity::getId)
                    .toList();
        });

        assertThat(profileIds).containsExactly(1);
    }

    @Test
    @DisplayName("Correctly unlinks a Profile from an User")
    void unlinkProfile() {
        Profile profile = getProfile("baseProfile");
        User user = getUser(player, profile);

        user.setProfiles(Set.of(profile));
        profile.setUser(user);

        sessionFactory.inTransaction(session -> {
            ProfileEntity entity = session.find(ProfileEntity.class, 1);
            entity.setUser(session.getReference(UserEntity.class, 1));
        });

        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();
        player.setOp(true);

        assertCommandSucceeds(player, "profile unlink baseProfile mockPlayer");
        server.getScheduler().waitAsyncTasksFinished();

        assertThat(profile.getUser()).isNull();
        assertThat(user.getProfiles().size()).isEqualTo(0);

        Integer userId = sessionFactory.fromTransaction(session -> {
            ProfileEntity entity = session.find(ProfileEntity.class, 1);
            return entity.getUser() == null ? null : entity.getUser().getId();
        });

        List<Integer> profileIds = sessionFactory.fromTransaction(session -> {
            UserEntity entity = session.find(UserEntity.class, 1);
            return entity.getProfiles().stream()
                    .map(ProfileEntity::getId)
                    .toList();
        });

        assertThat(userId).isNull();
        assertThat(profileIds.size()).isEqualTo(0);
    }

    @DisplayName("Updates a Profile")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("updateCaseProvider")
    void updateWithPerms(UpdateCase updateCase) {
        this.update(updateCase, true, () -> {
            assertCommandSucceeds(player, updateCase.fullCommand());
            server.getScheduler().waitAsyncTasksFinished();

            Profile profile = plugin.getGlobalRegistry().get(Profile.class).get(1);

            updateCase.consumer.accept(profile);

            Profile fromDB = sessionFactory.fromTransaction(session -> profileMapper.toModel(session.find(ProfileEntity_._full_profile, 1)));

            assertThat(fromDB)
                    .usingRecursiveComparison()
                    .withStrictTypeChecking()
                    .isEqualTo(profile);
        });
    }

    @DisplayName("Fails to update because the sender does not have the Permission")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("updateCaseProvider")
    void failUpdateNoPerm(UpdateCase updateCase) {
        this.update(updateCase, false, () -> {
            Exception exception = assertThrows(CommandSyntaxException.class, () -> dispatchCommand(player, updateCase.fullCommand()));

            assertThat(exception.getMessage()).contains("Incorrect argument");
        });
    }

    void update(UpdateCase updateCase, boolean givePermission, Runnable runnable) {
        getProfile("baseProfile");

        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();
        player.addAttachment(plugin, updateCase.permission, givePermission);

        runnable.run();
    }

    @DisplayName("Fails command")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("errorCaseProvider")
    void failsCommand(ErrorCase errorCase) {
        Profile profile1 = getProfile("baseProfile1");
        getProfile("baseProfile2");
        User user = getUser(player, profile1);
        user.setProfiles(Set.of(profile1));

        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();

        if (!errorCase.permission.isEmpty()) {
            player.addAttachment(plugin, errorCase.permission, true);
        }

        Exception exception = assertThrows(CommandSyntaxException.class, () -> dispatchCommand(player, errorCase.command));

        assertThat(exception.getMessage()).contains(errorCase.errorMessage);
    }

    static Stream<Arguments> updateCaseProvider() {
        return Stream.of(
                new UpdateCase("age 55", "sfmain.profile.update.age",
                        (pr) -> assertThat(pr.getAge()).isEqualTo(55)),
                new UpdateCase("name newFreeName", "sfmain.profile.update.name",
                        (pr) -> assertThat(pr.getName()).isEqualTo("newFreeName")),
                new UpdateCase("species Robot", "sfmain.profile.update.species",
                        (pr) -> assertThat(pr.getSpecies().id()).isEqualTo(2)),
                new UpdateCase("mastery Recycleur", "sfmain.profile.update.mastery",
                        (pr) -> assertThat(pr.getProfileMastery().getMastery().getId()).isEqualTo(2)),
                new UpdateCase("mastery Recycleur 3", "sfmain.profile.update.mastery",
                        (pr) -> {
                            assertThat(pr.getProfileMastery().getMastery().getId()).isEqualTo(2);
                            assertThat(pr.getProfileMastery().getLevel()).isEqualTo(3);
                        }),
                new UpdateCase("trait remove Fort", "sfmain.profile.update.trait.remove",
                        (pr) -> {
                            assertThat(pr.getProfileTraits().size()).isEqualTo(0);
                        }),
                new UpdateCase("trait add Colosse", "sfmain.profile.update.trait.add",
                        (pr) -> {
                            assertThat(pr.getProfileTraits().size()).isEqualTo(2);
                            List<String> traits = pr.getProfileTraits().stream()
                                    .map(ProfileTrait::toString)
                                    .toList();

                            assertThat(traits).containsExactlyInAnyOrder("Fort [testSpe]", "Colosse []");
                        }),
                new UpdateCase("trait add Colosse newSpe", "sfmain.profile.update.trait.add",
                        (pr) -> {
                            assertThat(pr.getProfileTraits().size()).isEqualTo(2);
                            List<String> traits = pr.getProfileTraits().stream()
                                    .map(ProfileTrait::toString)
                                    .toList();

                            assertThat(traits).containsExactlyInAnyOrder("Fort [testSpe]", "Colosse [newSpe]");
                        }),
                new UpdateCase("mastery_spe remove Cueilleur", "sfmain.profile.update.mastery_spe.remove", (pr) -> {
                    assertThat(pr.getProfileMastery().getMastery().getId()).isEqualTo(3);
                    assertThat(pr.getProfileMastery().getLevel()).isEqualTo(1);
                    assertThat(pr.getProfileMastery().getMasterySpecializations().size()).isEqualTo(0);
                }),
                new UpdateCase("mastery_spe add Cuisinier", "sfmain.profile.update.mastery_spe.add",
                        (pr) -> {
                            assertThat(pr.getProfileMastery().getMastery().getId()).isEqualTo(3);
                            assertThat(pr.getProfileMastery().getLevel()).isEqualTo(1);
                            assertThat(pr.getProfileMastery().getMasterySpecializations().size()).isEqualTo(2);
                            List<Integer> ids = pr.getProfileMastery().getMasterySpecializations().stream()
                                    .map(MasterySpecialization::getId)
                                    .toList();

                            assertThat(ids).containsExactlyInAnyOrder(3, 4);
                        })
        ).map(Arguments::arguments);
    }

    static Stream<Arguments> errorCaseProvider() {
        return Stream.of(
                new ErrorCase("profile create baseProfile1 Humain", "sfmain.profile.create", ErrorMessage.get("profile.profile_name_already_taken")),
                new ErrorCase("profile create newProfile nonexistent", "sfmain.profile.create", ErrorMessage.get("species.registry.unknown")),
                new ErrorCase("profile create newProfile nonexistent", "", "Incorrect argument"),
                new ErrorCase("profile delete nonexistent", "sfmain.profile.delete", ErrorMessage.get("profile.unknown")),
                new ErrorCase("profile delete baseProfile1", "", "Incorrect argument"),
                new ErrorCase("profile link baseProfile2 nonexistent", "sfmain.profile.link", ErrorMessage.get("user.unknown")),
                new ErrorCase("profile link baseProfile1 mockPlayer", "sfmain.profile.link", ErrorMessage.get("user.duplicate_profile")),
                new ErrorCase("profile unlink baseProfile1 mockPlayer", "", "Incorrect argument"),
                new ErrorCase("profile unlink baseProfile1 nonexistent", "sfmain.profile.unlink", ErrorMessage.get("user.unknown")),
                new ErrorCase("profile unlink baseProfile2 mockPlayer", "sfmain.profile.unlink", ErrorMessage.get("user.missing_profile"))
        ).map(Arguments::arguments);
    }

    private Profile getProfile(String name) {
        Profile profile = sessionFactory.fromTransaction(session -> {
            ProfileEntity entity = new ProfileEntity();
            entity.setName(name);
            entity.setAge(100);
            entity.setSpeciesId(1);
            entity.setProfileTraitEntities(Set.of(new ProfileTraitEntity(1, "testSpe", entity)));

            ProfileMasteryEntity masteryEntity = new ProfileMasteryEntity(entity, 3, 1);
            masteryEntity.setProfileMasterySpeEntities(Set.of(new ProfileMasterySpeEntity(3, masteryEntity)));

            entity.setProfileMasteryEntity(masteryEntity);

            session.persist(entity);
            session.flush();

            return profileMapper.toModel(entity);
        });

        plugin.getGlobalRegistry().get(Profile.class).register(profile);

        return profile;
    }

    private User getUser(PlayerMock player, Profile profile) {
        User user =  sessionFactory.fromTransaction(session -> {
            UserEntity entity = new UserEntity();
            entity.setMinecraftUUID(player.getUniqueId().toString());
            entity.setMinecraftName(player.getName());
            if (profile != null)
                entity.setActiveProfile(session.getReference(ProfileEntity.class, profile.getId()));

            session.persist(entity);
            session.flush();

            return userMapper.toModel(entity);
        });

        plugin.getGlobalRegistry().get(User.class).register(user);

        return user;
    }

    private record UpdateCase(
        String command,
        String permission,
        Consumer<Profile> consumer
    ) {
        public String fullCommand() {
            return "profile update baseProfile " + command;
        }

        @Override
        public @NonNull String toString() {
            return command;
        }
    }

    private record ErrorCase(
            String command,
            String permission,
            String errorMessage
    ) {
        @Override
        public @NonNull String toString() {
            return command + " => " + errorMessage;
        }
    }
}