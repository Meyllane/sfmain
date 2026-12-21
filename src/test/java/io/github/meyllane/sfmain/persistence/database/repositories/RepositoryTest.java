package io.github.meyllane.sfmain.persistence.database.repositories;

import com.zaxxer.hikari.HikariDataSource;
import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.mappers.ProfileMapper;
import io.github.meyllane.sfmain.application.mappers.ResourceSpotMapper;
import io.github.meyllane.sfmain.application.mappers.UserMapper;
import io.github.meyllane.sfmain.application.models.*;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity_;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.InvalidConfigurationException;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

class RepositoryTest {
    Repository<ProfileEntity, Profile> profileRepository;
    ProfileMapper profileMapper;
    Repository<ResourceSpotEntity, ResourceSpot> resourceSpotRepository;
    ResourceSpotMapper resourceSpotMapper;
    Fixtures fixtures;
    SessionFactory sessionFactory;
    GlobalRegistry globalRegistry;
    ServerMock server;
    TestSFMain plugin;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);
        World world = server.addSimpleWorld("testWorld");

        fixtures = new Fixtures();
        sessionFactory = plugin.getSessionFactory();
        fixtures.createSpecies();
        fixtures.createTrait();
        fixtures.createMastery();
        fixtures.createProfile(fixtures.species().getFirst());
        fixtures.createProfile(fixtures.species().getFirst());

        fixtures.createCustomItemTemplate();
        fixtures.createQuality();
        fixtures.createMasterySpecialization();

        fixtures.createResourceSpot(
                new Location(world, 0, 0, 0),
                fixtures.itemTemplates().getFirst(),
                fixtures.qualities().getFirst(),
                fixtures.masterySpecializations().getFirst()
        );

        fixtures.createResourceSpot(
                new Location(world, 1, 1, 1),
                fixtures.itemTemplates().getFirst(),
                fixtures.qualities().getFirst(),
                fixtures.masterySpecializations().getFirst()
        );

        globalRegistry = fixtures.createGlobalRegistry();

        profileMapper = new ProfileMapper(globalRegistry);
        profileRepository = new Repository<>(
                sessionFactory,
                ProfileEntity.class,
                profileMapper,
                ProfileEntity::new,
                ProfileEntity_.GRAPH_FULL_PROFILE
        );

        resourceSpotMapper = new ResourceSpotMapper(globalRegistry, server);
        resourceSpotRepository = new Repository<>(
                sessionFactory,
                ResourceSpotEntity.class,
                resourceSpotMapper,
                ResourceSpotEntity::new,
                null
        );
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("getAll - With graphPath argument")
    void getAllGraphPath() {
        fixtures.profiles().forEach(pr -> {
            pr.setProfileTraits(Set.of(
                    new ProfileTrait(fixtures.traits().getFirst(), "testSpe")
            ));
            ProfileMastery mastery = new ProfileMastery(fixtures.masteries().getFirst(), 1);
            mastery.setMasterySpecializations(Set.of(fixtures.masterySpecializations().getFirst()));
            pr.setProfileMastery(mastery);
            pr.setProfileRSInteractions(Set.of(
                    new ProfileRSInteraction(fixtures.resourceSpots().getFirst(), 1, LocalDateTime.now())
            ));
        });

        sessionFactory.inTransaction(session -> {
            for (Profile pr : fixtures.profiles()) {
                ProfileEntity entity = new ProfileEntity();
                profileMapper.updateEntity(session, entity, pr);
                session.persist(entity);
            }
            session.flush();
        });

        Set<Profile> all = profileRepository.getAll();

        assertThat(all.size()).isEqualTo(2);
        assertThat(all).containsAll(fixtures.profiles());
    }

    @Test
    @DisplayName("getAll - WithOUT graphPath argument")
    void getAllNoGraphPath() {
        sessionFactory.inTransaction(session -> {
            for (ResourceSpot spot : fixtures.resourceSpots()) {
                ResourceSpotEntity entity = new ResourceSpotEntity();
                resourceSpotMapper.updateEntity(session, entity, spot);
                session.persist(entity);
            }
            session.flush();
        });

        Set<ResourceSpot> all = resourceSpotRepository.getAll();

        assertThat(all.size()).isEqualTo(2);
        assertThat(all).containsAll(fixtures.resourceSpots());
    }

    @Test
    @DisplayName("Updates an Entity")
    void update() {
        sessionFactory.inTransaction(session -> {
            ProfileEntity entity = new ProfileEntity();
            profileMapper.updateEntity(session, entity, fixtures.profiles().getFirst());
            session.persist(entity);
            session.flush();
        });

        fixtures.profiles().getFirst().setName("NewTestName");

        profileRepository.update(fixtures.profiles().getFirst());

        Profile fromDB = sessionFactory.fromTransaction(session -> profileMapper.toModel(session.find(ProfileEntity.class, 1)));

        assertThat(fromDB)
                .usingRecursiveComparison()
                .isEqualTo(fixtures.profiles().getFirst());
    }

    @Test
    @DisplayName("Creates a new Entity and returns a Model of it")
    void create() {
        Profile created = profileRepository.create(fixtures.profiles().getFirst());

        Profile fromDB = sessionFactory.fromTransaction(session -> profileMapper.toModel(session.find(ProfileEntity.class, 1)));

        assertThat(created)
                .usingRecursiveComparison()
                .isEqualTo(fixtures.profiles().getFirst())
                .isEqualTo(fromDB);
    }

    @Test
    @DisplayName("Deletes an Entity")
    void delete() {
        sessionFactory.inTransaction(session -> {
            ProfileEntity entity = new ProfileEntity();
            profileMapper.updateEntity(session, entity, fixtures.profiles().getFirst());
            session.persist(entity);
            session.flush();
        });

        profileRepository.delete(fixtures.profiles().getFirst());

        ProfileEntity fromDB = sessionFactory.fromTransaction(session -> session.find(ProfileEntity.class, 1));

        assertThat(fromDB)
                .isNull();
    }
}