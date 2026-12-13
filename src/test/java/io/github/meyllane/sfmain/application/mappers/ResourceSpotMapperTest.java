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
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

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
        ResourceSpotEntity entity = createEntity();

        ResourceSpot spot = mapper.toModel(entity);

        assertEquals(1, spot.getId());
        assertEquals(new Location(server.getWorld("testWorld"), 1, 2, 3), spot.getLocation());
        assertEquals("testRS", spot.getName());
        assertEquals(fixtures.qualities().getFirst(), spot.getQuality());
        assertEquals(fixtures.itemTemplates().getFirst(), spot.getItemTemplate());
        assertEquals(fixtures.masterySpecializations().getFirst(), spot.getMasterySpecialization());
        assertEquals(20, spot.getMaxInteraction());
    }

    @DisplayName("Should correctly map to a model when specific parameters authorized to be null are null")
    @ParameterizedTest(name = "When {0} is null")
    @MethodSource("nullProviderEntity")
    void toModelWhenParameterNull(String key, Consumer<ResourceSpotEntity> consumer) {
        ResourceSpotEntity entity = createEntity();

        consumer.accept(entity);

        mapper.toModel(entity);
    }

    @Test
    @DisplayName("Updates entity")
    void updateEntity() {
        ResourceSpot model = createModel();
        ResourceSpotEntity entity = new ResourceSpotEntity();

        sessionFactory.inTransaction(session -> mapper.updateEntity(session, entity, model));

        assertEquals(1, entity.getxCoord());
        assertEquals(2, entity.getyCoord());
        assertEquals(3, entity.getzCoord());
        assertEquals(server.getWorld("testWorld").getUID().toString(), entity.getWorldUUID());
        assertEquals(1, entity.getCustomItemTemplateId());
        assertEquals(20, entity.getMaxInteraction());
        assertEquals(1, entity.getQualityId());
        assertEquals(1, entity.getMasterySpecializationId());
    }

    @DisplayName("Should update an entity when specific parameters authorized to be null are null")
    @ParameterizedTest(name = "When {0} is null")
    @MethodSource("nullProviderModel")
    void updateEntityWhenNull(String key, Consumer<ResourceSpot> consumer) {
        ResourceSpotEntity entity = new ResourceSpotEntity(1);
        ResourceSpot model = createModel();

        consumer.accept(model);

        sessionFactory.inTransaction(session -> mapper.updateEntity(session, entity, model));
    }

    static Stream<Arguments> nullProviderEntity() {
        return Stream.of(
                Arguments.arguments("CustomItemTemplateId", (Consumer<ResourceSpotEntity>) (spot) -> spot.setCustomItemTemplateId(999)),
                Arguments.arguments("QualityId", (Consumer<ResourceSpotEntity>) (spot) -> spot.setQualityId(999)),
                Arguments.arguments("MasterySpecializationId", (Consumer<ResourceSpotEntity>) (spot) -> spot.setMasterySpecializationId(999))
        );
    }

    static Stream<Arguments> nullProviderModel() {
        return Stream.of(
                Arguments.arguments("CustomItemTemplate", (Consumer<ResourceSpot>) (spot) -> spot.setItemTemplate(null)),
                Arguments.arguments("Quality", (Consumer<ResourceSpot>) (spot) -> spot.setQuality(null)),
                Arguments.arguments("MasterySpecialization", (Consumer<ResourceSpot>) (spot) -> spot.setMasterySpecialization(null))
        );
    }

    ResourceSpotEntity createEntity() {
        ResourceSpotEntity entity = new ResourceSpotEntity(1);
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
}