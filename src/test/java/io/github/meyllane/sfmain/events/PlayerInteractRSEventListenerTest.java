package io.github.meyllane.sfmain.events;

import com.zaxxer.hikari.HikariDataSource;
import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.persistence.database.entities.*;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.Location;
import org.bukkit.World;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@Disabled("Disabled until MockBukkit implements a way to simulate clicks on block")
class PlayerInteractRSEventListenerTest {

    ServerMock server;
    TestSFMain plugin;
    GlobalRegistry registry;
    Fixtures fixtures;
    Location spotLocation;
    World world;
    UUID playerUUID;

    @BeforeEach
    void setUp() {
        HikariDataSource source = DatabaseFactory.createDataSource(
                "jdbc:h2:mem:test;MODE=MySQL",
                "root",
                ""
        );

        SessionFactory sessionFactory = DatabaseFactory.createSessionFactory(source, TestSFMain.class.getClassLoader());

        playerUUID = UUID.randomUUID();
        sessionFactory.inTransaction(session -> {
            ProfileEntity profile = new ProfileEntity();
            profile.setName("testProfile");
            profile.setAge(100);
            profile.setSpeciesId(1);

            ProfileMasteryEntity profileMastery = new ProfileMasteryEntity(profile, 1, 1);
            profileMastery.setProfileMasterySpeEntities(Set.of(
                    new ProfileMasterySpeEntity(1, profileMastery)
            ));

            profile.setProfileMasteryEntity(profileMastery);

            session.persist(profile);

            UserEntity userEntity = new UserEntity(playerUUID.toString(), "mockPlayer");
            userEntity.setActiveProfile(profile);
            session.persist(userEntity);

            ResourceSpotEntity resourceSpotEntity = new ResourceSpotEntity(
                    "testSpot",
                    0,
                    2,
                    0,
                    world.getUID().toString(),
                    1,
                    1,
                    20,
                    1
            );

            session.persist(resourceSpotEntity);

            session.flush();
        });
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        world = server.addSimpleWorld("testWorld");

        registry = plugin.getGlobalRegistry();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void test() {
        PlayerMock player = new PlayerMock(server, "mockPlayer", playerUUID);
        server.addPlayer(player);
        server.getScheduler().performOneTick();
        server.getScheduler().waitAsyncTasksFinished();

        player.teleport(new Location(world, 0, 3, 0));

    }
}