package io.github.meyllane.sfmain.application.mappers;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.Location;
import org.bukkit.WorldCreator;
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

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;

class ResourceSpotMapperTest {
    ServerMock server;
    TestSFMain plugin;
    GlobalRegistry globalRegistry;
    ResourceSpotMapper mapper;
    Fixtures fixtures;
    SessionFactory sessionFactory;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);
        sessionFactory = plugin.getSessionFactory();

        server.createWorld(WorldCreator.name("testWorld"));

        fixtures = new Fixtures();

        fixtures.createQuality();
        fixtures.createMasterySpecialization();
        fixtures.createCustomItemTemplate();

        globalRegistry = fixtures.createGlobalRegistry();

        mapper = new ResourceSpotMapper(globalRegistry, server);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Maps an entity to a model")
    void toModel() {
        ResourceSpotEntity entity = createEntity(1);
        ResourceSpot mapped = mapper.toModel(entity);
        ResourceSpot expected = createModel();

        assertThat(mapped).hasNoNullFieldsOrProperties();
        assertThat(mapped)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @DisplayName("Should correctly map to a model when specific parameters authorized to be null are null")
    @ParameterizedTest(name = "When {0} is null")
    @MethodSource("nullProviderEntity")
    void toModelWhenParameterNull(NullCaseEntity nullCase) {
        ResourceSpotEntity entity = createEntity(1);
        nullCase.consumer.accept(entity);

        ResourceSpot mapped = mapper.toModel(entity);

        ResourceSpot expected = createModel();

        assertTrue(nullCase.predicate.test(mapped));

        assertThat(mapped)
                .usingRecursiveComparison()
                .ignoringFields(nullCase.name())
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("Updates entity")
    void updateEntity() {
        ResourceSpot model = createModel();
        ResourceSpotEntity entity = createEntity(null);

        ResourceSpot fromDB = sessionFactory.fromTransaction(session -> {
            session.persist(entity);
            session.flush();

            mapper.updateEntity(session, entity, model);

            session.flush();

            return mapper.toModel(session.find(ResourceSpotEntity.class, 1));
        });

        assertThat(fromDB)
                .usingRecursiveComparison()
                .isEqualTo(model);
    }

    @DisplayName("Should update an entity when specific model's parameters authorized to be null are null")
    @ParameterizedTest(name = "When {0} is null")
    @MethodSource("nullProviderModel")
    void updateEntityWhenNull(NullCaseModel nullCase) {
        ResourceSpot model = createModel();
        ResourceSpotEntity entity = createEntity(null);

        nullCase.consumer.accept(model);

        ResourceSpotEntity DBEntity = plugin.getSessionFactory().fromTransaction(session -> {
            mapper.updateEntity(session, entity, model);
            session.persist(entity);
            session.flush();

            return session.find(ResourceSpotEntity.class, 1);
        });

        assertTrue(nullCase.predicate.test(DBEntity));
        assertThat(mapper.toModel(DBEntity))
                .usingRecursiveComparison()
                .ignoringFields(nullCase.name())
                .isEqualTo(model);
    }

    static Stream<Arguments> nullProviderEntity() {
        return Stream.of(
                new NullCaseEntity("itemTemplate", (r) -> r.setCustomItemTemplateId(999), r -> r.getItemTemplate() == null),
                new NullCaseEntity("quality", (r) -> r.setQualityId(999), r -> r.getQuality() == null),
                new NullCaseEntity("masterySpecialization", (r) -> r.setMasterySpecializationId(999), r -> r.getMasterySpecialization() == null)
        ).map(Arguments::arguments);
    }

    static Stream<Arguments> nullProviderModel() {
        return Stream.of(
                new NullCaseModel("customItemTemplateId", (r) -> r.setItemTemplate(null), r -> r.getCustomItemTemplateId() == null),
                new NullCaseModel("qualityId", (r) -> r.setQuality(null), r -> r.getQualityId() == null),
                new NullCaseModel("masterySpecializationId", (r) -> r.setMasterySpecialization(null), r -> r.getMasterySpecializationId() == null)
        ).map(Arguments::arguments);
    }

    ResourceSpotEntity createEntity(Integer id) {
        ResourceSpotEntity entity = new ResourceSpotEntity(id);
        entity.setName("testRS");
        entity.setLocation(new Location(
                server.getWorld("testWorld"),
                1,2,3
        ));
        entity.setCustomItemTemplateId(1);
        entity.setQualityId(1);
        entity.setMasterySpecializationId(1);
        entity.setMaxInteraction(20);

        return entity;
    }

    ResourceSpot createModel() {
        return new ResourceSpot(
                1,
                "testRS",
                new Location(server.getWorld("testWorld"), 1, 2, 3),
                fixtures.itemTemplates().getFirst(),
                20,
                fixtures.qualities().getFirst(),
                fixtures.masterySpecializations().getFirst()
        );
    }

    public record NullCaseEntity(
            String name,
            Consumer<ResourceSpotEntity> consumer,
            Predicate<ResourceSpot> predicate
    ) {
        @Override
        public @NonNull String toString() {
            return name;
        }
    }

    public record NullCaseModel(
            String name,
            Consumer<ResourceSpot> consumer,
            Predicate<ResourceSpotEntity> predicate
    ) {
        @Override
        public @NonNull String toString() {
            return name;
        }
    }
}