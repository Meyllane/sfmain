package io.github.meyllane.sfmain.application.mappers;

import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;

class UserMapperTest {

    HikariDataSource source;
    SessionFactory sessionFactory;
    Fixtures fixtures;
    GlobalRegistry globalRegistry;
    UserMapper mapper;
    UUID sharedUUID;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString("""
                url: jdbc:h2:mem:test;MODE=MySQL
                user: "root"
                password: ""
                """);

        source = DatabaseFactory.createDataSource(config);
        sessionFactory = DatabaseFactory.createSessionFactory(source, TestSFMain.class.getClassLoader());

        fixtures = new Fixtures();
        fixtures.createSpecies();
        fixtures.createProfile(fixtures.species().getFirst());
        fixtures.createProfile(fixtures.species().getFirst());
        fixtures.createProfile(fixtures.species().getFirst());

        sharedUUID = UUID.randomUUID();

        sessionFactory.inTransaction(session -> {
            UserEntity entity = createEntity(null, sharedUUID);
            session.persist(entity);
            session.flush();

            for (Profile pr : fixtures.profiles()) {
                ProfileEntity pe = new ProfileEntity();
                pe.setName(pr.getName());
                pe.setAge(pr.getAge());
                pe.setSpeciesId(pr.getSpecies().id());
                session.persist(pe);
            }

            session.flush();
        });

        globalRegistry = fixtures.createGlobalRegistry();
        mapper = new UserMapper(globalRegistry.get(Profile.class));
    }

    @AfterEach
    void tearDown() {
        source.close();
        sessionFactory.close();
    }

    @Test
    @DisplayName("Maps to a model")
    void toModel() {
        User model = sessionFactory.fromTransaction(session -> {
            UserEntity entity = session.createSelectionQuery("FROM UserEntity WHERE ID=?1", UserEntity.class)
                    .setParameter(1, 1)
                    .getResultList()
                    .getFirst();

            return mapper.toModel(entity);
        });

        User expected = createModel(sharedUUID);

        assertThat(model)
                .usingRecursiveComparison()
                .isEqualTo(expected);

        assertThat(model)
                .hasNoNullFieldsOrPropertiesExcept("activeProfile");
    }

    @Test
    @DisplayName("Maps to a model and correctly links the linked Profiles")
    void toModelProfiles() {
        User model = sessionFactory.fromTransaction(session -> {
            List<ProfileEntity> profiles = session.createSelectionQuery("FROM ProfileEntity WHERE ID in (1, 2)", ProfileEntity.class)
                    .getResultList();

            for (ProfileEntity pe : profiles) {
                pe.setUser(session.getReference(UserEntity.class, 1));
            }

            session.flush();

            UserEntity userEntity = session.find(UserEntity.class, 1);
            return mapper.toModel(userEntity);
        });

        User expected = createModel(sharedUUID);
        expected.setProfiles(Set.of(
                fixtures.profiles().getFirst(),
                fixtures.profiles().get(1)
        ));

        assertThat(model)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("Maps to a model and correctly links to the active Profile")
    void toModelActiveProfile() {
        User model = sessionFactory.fromTransaction(session -> {
            UserEntity entity = session.find(UserEntity.class, 1);
            entity.setActiveProfile(session.getReference(ProfileEntity.class, 1));

            session.flush();
            return mapper.toModel(entity);
        });

        User expected = createModel(sharedUUID);
        expected.setActiveProfile(fixtures.profiles().getFirst());

        assertThat(model)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("Maps to a model and assigns the correct user to the owned Profiles but does not change the activeProfile")
    void toModelProfilesAndActive() {
        User model = sessionFactory.fromTransaction(session -> {
            ProfileEntity owned = session.find(ProfileEntity.class, 1);
            owned.setUser(session.getReference(UserEntity.class, 1));

            UserEntity userEntity = session.find(UserEntity.class, 1);
            userEntity.setActiveProfile(session.getReference(ProfileEntity.class, 2));

            session.flush();

            return mapper.toModel(userEntity);
        });

        assertThat(model.getActiveProfile())
                .isNotNull()
                .usingRecursiveComparison()
                .isEqualTo(fixtures.profiles().get(1));

        assertThat(model.getActiveProfile().getUser())
                .isNull();

        assertThat(model.getProfiles().size()).isEqualTo(1);
        assertThat(new ArrayList<>(model.getProfiles()).get(0).getUser().getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("Updates an Entity")
    void updateEntity() {
        UUID otherUUID = UUID.randomUUID();
        String mcName = "AnotherMinecraftName";

        User model = createModel(otherUUID);
        model.setMinecraftName(mcName);

        UserEntity expected = createEntity(1, otherUUID);
        expected.setMinecraftName(mcName);

        User fromDB = sessionFactory.fromTransaction(session -> {
            UserEntity entity = session.find(UserEntity.class, 1);
            mapper.updateEntity(session, entity, model);
            session.flush();

            return mapper.toModel(entity);
        });

        assertThat(fromDB)
                .usingRecursiveComparison()
                .isEqualTo(model);
    }

    public User createModel(UUID uuid) {
        return new User(1, uuid.toString(), "TestMinecraftName");
    }

    public UserEntity createEntity(Integer id, UUID uuid) {
        return new UserEntity(
                id,
                uuid.toString(),
                "TestMinecraftName"
        );
    }
}