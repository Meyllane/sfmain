package io.github.meyllane.sfmain.application.loaders.support;

import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.mappers.ProfileMapper;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity_;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class LoaderSupportTest {

    GlobalRegistry globalRegistry;
    Fixtures fixtures;
    String yamlString = """
            traits:
              - ID: 1
                name: "Fort"
                description: "Temp description"
            
              - ID: 2
                name: "Colosse"
                description: "Temp description"
            """;
    ProfileMapper profileMapper;
    Repository<ProfileEntity, Profile> profileRepository;
    HikariDataSource source;
    SessionFactory sessionFactory;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        fixtures = new Fixtures();
        fixtures.createSpecies();
        fixtures.createProfile(fixtures.species().getFirst());
        fixtures.createProfile(fixtures.species().getFirst());
        source = DatabaseFactory.createDataSource(fixtures.getDatabaseYamlConfiguration());
        sessionFactory = DatabaseFactory.createSessionFactory(source, TestSFMain.class.getClassLoader());

        globalRegistry = fixtures.createGlobalRegistry();
        fixtures.profiles().forEach(pr -> globalRegistry.get(Profile.class).remove(pr));
        profileMapper = new ProfileMapper(globalRegistry);
        profileRepository = new Repository<>(
                sessionFactory,
                ProfileEntity.class,
                profileMapper,
                ProfileEntity::new,
                ProfileEntity_.GRAPH_FULL_PROFILE
        );
    }

    @AfterEach
    void tearDown() {
        source.close();
        sessionFactory.close();
    }

    @Test
    @DisplayName("Correctly loads from a YamlConfiguration")
    void fromYamlConfiguration() throws InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(yamlString);
        LoadReport report = LoaderSupport.fromYamlConfiguration(
                "trait",
                config,
                "traits",
                globalRegistry.get(Trait.class),
                Trait::fromMap
        );

        Registry<Trait> traitRegistry = globalRegistry.get(Trait.class);
        Trait[] expected = List.of(
                new Trait(1, "Fort", "Temp description"),
                new Trait(2, "Colosse", "Temp description")
        ).toArray(Trait[]::new);

        assertThat(report.getNumberLoaded()).isEqualTo(2);
        assertThat(report.getErrorReports().size()).isEqualTo(0);
        assertThat(traitRegistry.values().size()).isEqualTo(2);
        assertThat(traitRegistry.values()).containsExactlyInAnyOrder(expected);
    }

    @Test
    @DisplayName("Correctly reports an error when it arises but does not stop others from correctly loading")
    void errorYamlConfiguration() throws InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString("""
            traits:
              - ID: 1
                description: "Temp description"
            
              - ID: 2
                name: "Colosse"
                description: "Temp description"
            """); // ID 1 does not have a name attribute, should raise an Error
        LoadReport report = LoaderSupport.fromYamlConfiguration(
                "trait",
                config,
                "traits",
                globalRegistry.get(Trait.class),
                Trait::fromMap
        );

        Registry<Trait> traitRegistry = globalRegistry.get(Trait.class);
        Trait[] expected = List.of(new Trait(2, "Colosse", "Temp description")).toArray(Trait[]::new);

        assertThat(report.getNumberLoaded()).isEqualTo(1);
        assertThat(report.getErrorReports().size()).isEqualTo(1);
        assertThat(report.getErrorReports().getFirst().errorMessage())
                .contains(ErrorMessage.get("trait.null_name"));
        assertThat(traitRegistry.values()).containsExactlyInAnyOrder(expected);
    }

    @Test
    @DisplayName("Correctly loads from a Repository")
    void fromRepository() {
        sessionFactory.inTransaction(session -> {
            for (Profile pr : fixtures.profiles()) {
                ProfileEntity entity = new ProfileEntity();
                profileMapper.updateEntity(session, entity, pr);
                session.persist(entity);
            }

            session.flush();
        });

        LoadReport report = LoaderSupport.fromRepository(
                "profiles",
                globalRegistry.get(Profile.class),
                profileRepository
        );

        assertThat(report.getErrorReports().size()).isEqualTo(0);
        assertThat(report.getNumberLoaded()).isEqualTo(2);
        assertThat(globalRegistry.get(Profile.class).values()).containsExactlyInAnyOrder(
                fixtures.profiles().toArray(Profile[]::new)
        );
    }
}