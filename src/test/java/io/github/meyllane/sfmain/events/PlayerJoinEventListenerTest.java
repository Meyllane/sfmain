package io.github.meyllane.sfmain.events;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.mappers.UserMapper;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.*;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.HamcrestCondition.matching;
import static org.mockbukkit.mockbukkit.matcher.plugin.PluginManagerFiredEventClassMatcher.hasFiredEventInstance;

class PlayerJoinEventListenerTest {

    ServerMock server;
    TestSFMain plugin;
    UserMapper userMapper;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);
        server.addSimpleWorld("testWorld");

        userMapper = new UserMapper(plugin.getGlobalRegistry().get(Profile.class));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Event is fired when a player joins")
    void firesEventOnJoin() {
        UUID uuid = UUID.randomUUID();
        PlayerMock player = new PlayerMock(server, "mockPlayer", uuid);
        server.addPlayer(player);
        assertThat(server.getPluginManager())
                .is(matching(hasFiredEventInstance(PlayerJoinEvent.class)));
    }

    @Test
    @DisplayName("Creates a new User when a player connects for the first time")
    void createsUserOnNewPlayer() {
        UUID uuid = UUID.randomUUID();
        PlayerMock player = new PlayerMock(server, "mockPlayer", uuid);
        server.addPlayer(player);
        server.getScheduler().performTicks(1);
        server.getScheduler().waitAsyncTasksFinished();

        UserEntity entity = plugin.getSessionFactory().fromTransaction(session -> session.find(UserEntity.class, 1));

        User expected = new User(1, uuid.toString(), "mockPlayer");
        Registry<User> userRegistry = plugin.getGlobalRegistry().get(User.class);

        assertThat(entity).isNotNull();
        assertThat(userRegistry.values().size()).isEqualTo(1);
        assertThat(userRegistry.get(1))
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("Does not create a new User if one is already attributed to the player")
    void findsUser() {
        UUID uuid = UUID.randomUUID();
        PlayerMock player = new PlayerMock(server, "mockPlayer", uuid);

        User user = plugin.getSessionFactory().fromTransaction(session -> {
            UserEntity entity = new UserEntity(uuid.toString(), "mockPlayer");
            session.persist(entity);
            session.flush();
            return userMapper.toModel(entity);
        });

        plugin.getGlobalRegistry().get(User.class).register(user);

        server.addPlayer(player);
        server.getScheduler().performOneTick();
        server.getScheduler().waitAsyncTasksFinished();

        int nbUser = plugin.getSessionFactory().fromTransaction(session -> {
            return session.createSelectionQuery("FROM UserEntity", UserEntity.class)
                    .getResultList()
                    .size();
        });

        assertThat(nbUser).isEqualTo(1);
        assertThat(plugin.getGlobalRegistry().get(User.class).values().size()).isEqualTo(1);
    }

    @Test
    @DisplayName("Updates the User minecraft name if the player has changed minecraft name")
    void updateMcName() {
        UUID uuid = UUID.randomUUID();
        PlayerMock player = new PlayerMock(server, "mockPlayer", uuid);
        server.addPlayer(player);
        server.getScheduler().performOneTick();
        server.getScheduler().waitAsyncTasksFinished();
        player.disconnect();

        player.setName("newName");

        server.addPlayer(player);
        server.getScheduler().performOneTick();
        server.getScheduler().waitAsyncTasksFinished();

        Registry<User> userRegistry = plugin.getGlobalRegistry().get(User.class);

        UserEntity entity = plugin.getSessionFactory().fromTransaction(session -> session.find(UserEntity.class, 1));

        assertThat(entity)
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .ignoringFields("id", "profiles")
                .isEqualTo(new UserEntity(uuid.toString(), "newName"));

        assertThat(userRegistry.values().size()).isEqualTo(1);
        assertThat(userRegistry.get(1))
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(new User(1, uuid.toString(), "newName"));
    }
}