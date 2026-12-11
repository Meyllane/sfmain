package io.github.meyllane.sfmain.application.mappers;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.*;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ProfileRSInteraction;
import io.github.meyllane.sfmain.application.models.ProfileTrait;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.*;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.Location;
import org.bukkit.WorldCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ProfileMapperTest {
    ServerMock server;
    SFMain plugin;
    Fixtures fixtures;
    GlobalRegistry globalRegistry;
    ProfileMapper mapper;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        server.createWorld(WorldCreator.name("test"));
        Location loc = new Location(server.getWorld("test"), 0, 0, 0);

        fixtures = new Fixtures();

        fixtures.createSpecies();
        MasterySpecialization spe = fixtures.createMasterySpecialization();
        fixtures.createMasterySpecialization();

        Mastery mastery = fixtures.createMastery();
        mastery.setSpecializations(Set.of(spe));
        fixtures.createTrait();
        fixtures.createTrait();
        Quality quality = fixtures.createQuality();
        CustomItemTemplate template = fixtures.createCustomItemTemplate();
        fixtures.createResourceSpot(loc, template, quality, spe);
        fixtures.createResourceSpot(new Location(server.getWorld("test"), 1, 1, 1), template, quality, spe);

        globalRegistry = fixtures.createGlobalRegistry();

        mapper = new ProfileMapper(globalRegistry);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Maps to a model with the base information")
    void toModelBasic() {
        ProfileEntity entity = createBaseEntity();

        Profile model = mapper.toModel(entity);

        assertEquals(entity.getName(), model.getName());
        assertEquals(entity.getAge(), model.getAge());
        assertEquals(entity.getSpeciesId(), model.getSpecies().id());
        assertEquals(entity.getDescription(), model.getDescription());
        assertNull(entity.getProfileMasteryEntity());
        assertEquals(0, entity.getProfileRSInteractionEntities().size());
        assertEquals(0, entity.getProfileTraitEntities().size());
    }

    @Test
    @DisplayName("Maps to a model with Traits")
    void toModelTraits() {
        ProfileEntity entity = createBaseEntity();
        entity.setProfileTraitEntities(Set.of(
                new ProfileTraitEntity(fixtures.traits().get(0).getId(), "", entity),
                new ProfileTraitEntity(fixtures.traits().get(1).getId(), "TestSpe", entity)
        ));

        Profile model = mapper.toModel(entity);

        List<ProfileTrait> traits = model.getProfileTraits().stream().toList();

        assertEquals(2, traits.size());
        assertTrue(traits.contains(new ProfileTrait(fixtures.traits().get(0), "")));
        assertTrue(traits.contains(new ProfileTrait(fixtures.traits().get(1), "TestSpe")));
    }

    @Test
    @DisplayName("Maps to a model with Mastery without MasterySpecializations")
    void toModelMastery() {
        ProfileEntity entity = createBaseEntity();

        entity.setProfileMasteryEntity(new ProfileMasteryEntity(entity, fixtures.masteries().get(0).getId(), 2));

        Profile model = mapper.toModel(entity);

        assertEquals(fixtures.masteries().get(0), model.getProfileMastery().getMastery());
        assertEquals(2, model.getProfileMastery().getLevel());
        assertEquals(0, model.getProfileMastery().getMasterySpecializations().size());
    }

    @Test
    @DisplayName("Maps to a model with Mastery with MasterySpecializations")
    void toModelMasteryWithSpe() {
        ProfileEntity entity = createBaseEntity();

        ProfileMasteryEntity masteryEntity = new ProfileMasteryEntity(entity, fixtures.masteries().get(0).getId(), 2);
        masteryEntity.setProfileMasterySpeEntities(Set.of(
                new ProfileMasterySpeEntity(1, masteryEntity),
                new ProfileMasterySpeEntity(2, masteryEntity)
        ));
        entity.setProfileMasteryEntity(masteryEntity);

        Profile model = mapper.toModel(entity);

        assertEquals(fixtures.masteries().get(0), model.getProfileMastery().getMastery());
        assertEquals(2, model.getProfileMastery().getLevel());
        assertEquals(2, model.getProfileMastery().getMasterySpecializations().size());
        assertTrue(model.getProfileMastery().getMasterySpecializations().contains(fixtures.masterySpecializations().get(0)));
        assertTrue(model.getProfileMastery().getMasterySpecializations().contains(fixtures.masterySpecializations().get(1)));
    }

    @Test
    @DisplayName("Maps to a model with ResourceSpotInteraction")
    void toModelRSInteraction() {
        ProfileEntity entity = createBaseEntity();

        ResourceSpotEntity rsEntity1 = new ResourceSpotEntity(1);
        ResourceSpotEntity rsEntity2 = new ResourceSpotEntity(2);

        LocalDateTime time = LocalDateTime.now();

        entity.setProfileRSInteractionEntities(Set.of(
                new ProfileRSInteractionEntity(entity, rsEntity1, 1, time),
                new ProfileRSInteractionEntity(entity, rsEntity2, 10, time)
        ));

        Profile model = mapper.toModel(entity);

        List<ProfileRSInteraction> interactions = model.getProfileRSInteractions().stream().toList();

        assertEquals(2, interactions.size());
        assertTrue(interactions.contains(new ProfileRSInteraction(fixtures.resourceSpots().get(0), 1, time)));
        assertTrue(interactions.contains(new ProfileRSInteraction(fixtures.resourceSpots().get(1), 10, time)));
    }

    @Test
    @DisplayName("Fails to map to model when the Species ID is unknown")
    void failsModelUnknownSpecies() {
        ProfileEntity entity = createBaseEntity();
        entity.setSpeciesId(999);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> mapper.toModel(entity));

        assertEquals(
                String.format(ErrorMessage.get("registry.species.unknown_id"), entity.getSpeciesId()),
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Fails to map to model when the Mastery ID is unknown")
    void failsModelUnknownMastery() {
        ProfileEntity entity = createBaseEntity();
        entity.setProfileMasteryEntity(new ProfileMasteryEntity(entity, 999, 1));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> mapper.toModel(entity));

        assertEquals(
                String.format(ErrorMessage.get("registry.mastery.unknown_id"), entity.getProfileMasteryEntity().getMasteryId()),
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Fails to map to model when MasterySpe ID is unknown")
    void failsModelUnknownMasterySpe() {
        ProfileEntity entity = createBaseEntity();
        ProfileMasteryEntity masteryEntity = new ProfileMasteryEntity(entity, 1, 1);
        ProfileMasterySpeEntity speEntity = new ProfileMasterySpeEntity(999, masteryEntity);
        masteryEntity.setProfileMasterySpeEntities(Set.of(
                speEntity
        ));
        entity.setProfileMasteryEntity(masteryEntity);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> mapper.toModel(entity));

        assertEquals(
                String.format(ErrorMessage.get("registry.mastery_spe.unknown_id"), speEntity.getMasterySpecializationId()),
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Fails to map to model when Trait ID is unknown")
    void failsModelUnknowTrait() {
        ProfileEntity entity = createBaseEntity();
        ProfileTraitEntity traitEntity = new ProfileTraitEntity(999, "", entity);
        entity.setProfileTraitEntities(Set.of(traitEntity));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> mapper.toModel(entity));

        assertEquals(
                String.format(ErrorMessage.get("registry.trait.unknown_id"), traitEntity.getTraitId()),
                exception.getMessage()
        );
    }

    ProfileEntity createBaseEntity() {
        ProfileEntity entity = new ProfileEntity();
        entity.setName("TestName");
        entity.setAge(100);
        entity.setDescription("TestDesc");
        entity.setSpeciesId(fixtures.species().getFirst().id());

        return entity;
    }
}