package io.github.meyllane.sfmain.application.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.zaxxer.hikari.HikariDataSource;
import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.mappers.ProfileMapper;
import io.github.meyllane.sfmain.application.mappers.UserMapper;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import net.kyori.adventure.text.Component;
import org.hibernate.SessionFactory;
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

import java.awt.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static dev.jorel.commandapi.CommandAPITestUtilities.*;

class UserCommandTest {

    SessionFactory sessionFactory;
    ServerMock server;
    TestSFMain plugin;
    PlayerMock player;
    UserMapper userMapper;
    ProfileMapper profileMapper;

    private final String SET_ACTIVE_PROFILE_PERM = "sfmain.user.set_active_profile";

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        sessionFactory = plugin.getSessionFactory();

        profileMapper = new ProfileMapper(plugin.getGlobalRegistry());
        userMapper = new UserMapper(plugin.getGlobalRegistry().get(Profile.class));

        sessionFactory.inTransaction(session -> {

            for (int i = 1; i <= 2; i++) {
                ProfileEntity profile = new ProfileEntity();
                profile.setAge(100);
                profile.setName("TestProfile" + i);
                profile.setSpeciesId(1);
                session.persist(profile);
                session.flush();
                plugin.getGlobalRegistry().get(Profile.class).register(profileMapper.toModel(profile));

                UserEntity user = new UserEntity();
                user.setMinecraftName("mockPlayer"+i);
                user.setMinecraftUUID(UUID.randomUUID().toString());

                session.persist(user);
                session.flush();
                plugin.getGlobalRegistry().get(User.class).register(userMapper.toModel(user));
            }
        });

        server.addSimpleWorld("testWorld");
        player = new PlayerMock(server, "mockPlayer1", UUID.fromString(plugin.getGlobalRegistry().get(User.class).get(1).getMinecraftUUID()));
        player.addAttachment(plugin, SET_ACTIVE_PROFILE_PERM, true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Sets the active profile of a User")
    void setActiveProfile() {
        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();

        assertCommandSucceedsWithArguments(
                player,
                "user set_active_profile mockPlayer1 TestProfile1",
                "mockPlayer1", "TestProfile1"
        );
        server.getScheduler().waitAsyncTasksFinished();

        Registry<User> userRegistry = plugin.getGlobalRegistry().get(User.class);
        Profile expectedActiveProfile = plugin.getGlobalRegistry().get(Profile.class).get(1);

        User fromDB = sessionFactory.fromTransaction(session -> {
            UserEntity entity = session.find(UserEntity.class, 1);
            return userMapper.toModel(entity);
        });

        assertThat(userRegistry.get(1))
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(fromDB);

        assertThat(userRegistry.get(1).getActiveProfile()).isNotNull();

        assertThat(userRegistry.get(1).getActiveProfile())
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(expectedActiveProfile);

        assertThat(player.displayName()).isEqualTo(Component.text("TestProfile1"));
    }

    @Test
    @DisplayName("Gives the correct suggestions for userName")
    void suggestUserName() {
        assertCommandSuggests(player, "user set_active_profile ", "mockPlayer1", "mockPlayer2");
    }

    @Test
    @DisplayName("Gives the correct suggestions for profileName")
    void suggestProfileName() {
        assertCommandSuggests(player, "user set_active_profile mockPlayer1 ", "TestProfile1", "TestProfile2");
    }

    @DisplayName("Fails when the command is malformed")
    @ParameterizedTest(name = "Fails when {0} is not found in GlobalRegistry")
    @MethodSource("provideErrorCase")
    void parameterUnknownCase(ParameterUnknownCase errorCase) {
        List<String> args = new java.util.ArrayList<>(List.of("user set_active_profile", "mockPlayer1", "TestProfile1"));

        args.set(errorCase.index, errorCase.value);
        String command = String.join(" ", args);

        assertCommandFails(player, command, appendErrorMessage(errorCase.errorMessage));
    }

    static Stream<Arguments> provideErrorCase() {
        return Stream.of(
                new ParameterUnknownCase(1, "userName", "nonexistent", ErrorMessage.get("user.unknown")),
                new ParameterUnknownCase(2, "profileName", "nonexistent", ErrorMessage.get("profile.unknown"))
        ).map(Arguments::arguments);
    }

    private record ParameterUnknownCase(
            int index,
            String parameterName,
            String value,
            String errorMessage
    ) {
        @Override
        public @NonNull String toString() {
            return parameterName;
        }
    }

    @Test
    @DisplayName("Fails when the player does not have the correct permission")
    void noPerm() {
        player.addAttachment(plugin, SET_ACTIVE_PROFILE_PERM, false);
        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();

        assertCommandFails(player, "user set_active_profile mockPlayer1 TestProfile1", "Incorrect argument for command at position 5: user <--[HERE]");
    }

    private String appendErrorMessage(String errorMessage) {
        return "[SFMain] " + errorMessage;
    }
}