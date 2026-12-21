package io.github.meyllane.sfmain.application.mappers;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.models.*;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.*;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.Location;
import org.bukkit.World;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class ProfileMapperTest {
    ServerMock server;
    TestSFMain plugin;
    Fixtures fixtures;
    GlobalRegistry globalRegistry;
    ProfileMapper mapper;
    SessionFactory sessionFactory;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        World world = server.addSimpleWorld("test");
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        sessionFactory = plugin.getSessionFactory();

        Location loc = new Location(world, 0, 0, 0);

        fixtures = new Fixtures();

        fixtures.createSpecies();
        MasterySpecialization spe = fixtures.createMasterySpecialization();
        fixtures.createMasterySpecialization();

        Mastery mastery = fixtures.createMastery();
        fixtures.createMastery();
        mastery.setSpecializations(Set.of(spe));
        fixtures.createTrait();
        fixtures.createTrait();
        fixtures.createTrait();
        Quality quality = fixtures.createQuality();
        CustomItemTemplate template = fixtures.createCustomItemTemplate();
        fixtures.createResourceSpot(loc, template, quality, spe);
        fixtures.createResourceSpot(new Location(world, 1, 1, 1), template, quality, spe);

        globalRegistry = fixtures.createGlobalRegistry();

        mapper = new ProfileMapper(globalRegistry);

        sessionFactory.inTransaction(session -> {
            ResourceSpot spot = fixtures.resourceSpots().getFirst();
            ResourceSpotEntity rsEntity = new ResourceSpotEntity();
            rsEntity.setName(spot.getName());
            rsEntity.setQualityId(spot.getQuality().id());
            rsEntity.setMasterySpecializationId(spot.getMasterySpecialization().id());
            rsEntity.setCustomItemTemplateId(spot.getItemTemplate().getId());
            rsEntity.setMaxInteraction(20);
            rsEntity.setLocation(loc);

            session.persist(rsEntity);
            session.flush();
        });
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
        ProfileEntity entity = plugin.getSessionFactory().fromTransaction(session -> {
            ProfileEntity newEntity = createBaseEntity();
            session.persist(newEntity);
            session.flush();
            return newEntity;
        });

        ResourceSpotEntity rsEntity1 = new ResourceSpotEntity(1);
        ResourceSpotEntity rsEntity2 = new ResourceSpotEntity(2);

        LocalDateTime time = LocalDateTime.now();

        entity.setProfileRSInteractionEntities(Set.of(
                new ProfileRSInteractionEntity(1, entity, rsEntity1, 1, time),
                new ProfileRSInteractionEntity(2, entity, rsEntity2, 10, time)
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

    @Test
    @DisplayName("Updates an Entity")
    void updateEntityBasic() {
        Profile profile = createBaseModel();
        ProfileEntity entity = new ProfileEntity();

        plugin.getSessionFactory().inTransaction(session -> {
            mapper.updateEntity(session, entity, profile);
            session.persist(entity);
            session.flush();
            ProfileEntity fromDB = getFromDB(session, 1);

            assertEquals(profile.getName(), fromDB.getName());
            assertEquals(profile.getAge(), fromDB.getAge());
            assertEquals(profile.getDescription(), fromDB.getDescription());
            assertEquals(profile.getSpecies().id(), fromDB.getSpeciesId());
            assertEquals(0, fromDB.getProfileTraitEntities().size());
            assertEquals(0, fromDB.getProfileRSInteractionEntities().size());
            assertNull(fromDB.getProfileMasteryEntity());
        });
    }

    @Test
    @DisplayName("Updates an Entity's Traits when there were none before")
    void updateEntityTraitsNew() {
        Profile model = createBaseModel();
        model.setProfileTraits(Set.of(
                new ProfileTrait(fixtures.traits().getFirst(), ""),
                new ProfileTrait(fixtures.traits().get(1), "TestSpe")
        ));

        ProfileEntity entity = new ProfileEntity();

        plugin.getSessionFactory().inTransaction(session -> {
            mapper.updateEntity(session, entity, model);
            session.persist(entity);
            session.flush();

            ProfileEntity fromDB = getFromDB(session, 1);

            Set<ProfileTraitEntity> entityTraits = fromDB.getProfileTraits();

            assertEquals(2, fromDB.getProfileTraitEntities().size());
            assertTrue(entityTraits.contains(new ProfileTraitEntity(1, "", fromDB)));
            assertTrue(entityTraits.contains(new ProfileTraitEntity(2, "TestSpe", fromDB)));
        });
    }

    @Test
    @DisplayName("Updates an Entity's Traits when there were some before")
    void updateEntityTraits() {
        ProfileEntity entity = createBaseEntity();
        entity.setProfileTraitEntities(Set.of(
                new ProfileTraitEntity(1, "", entity),
                new ProfileTraitEntity(2, "TestSpe", entity)
        ));

        plugin.getSessionFactory().inTransaction(session -> {
            session.persist(entity);
            session.flush();

            Profile model = createBaseModel();
            model.setProfileTraits(Set.of(
                    new ProfileTrait(fixtures.traits().get(1), "NewTestSpe"),
                    new ProfileTrait(fixtures.traits().get(2), "")
            ));

            mapper.updateEntity(session, entity, model);
            session.flush();

            Profile fromDB = mapper.toModel(getFromDB(session, 1));

            assertEquals(model, fromDB);
        });
    }

    @Test
    @DisplayName("Updates an Entity's Mastery when there was none before")
    void updateEntityMasteryNew() {
        ProfileEntity entity = new ProfileEntity();

        Profile model = createBaseModel();
        model.setProfileMastery(new ProfileMastery(fixtures.masteries().getFirst(), 1));

        plugin.getSessionFactory().inTransaction(session -> {
            mapper.updateEntity(session, entity, model);
            session.persist(entity);
            session.flush();

            ProfileEntity fromDB = getFromDB(session, 1);

            assertEquals(fixtures.masteries().getFirst().getId(), fromDB.getProfileMasteryEntity().getMasteryId());
            assertEquals(1, fromDB.getProfileMasteryEntity().getLevel());
            assertEquals(0, fromDB.getProfileMasteryEntity().getProfileMasterySpeEntities().size());
        });
    }

    @Test
    @DisplayName("Updates an Entity's Mastery's level with no other changes")
    void updateEntityMasteryLevel() {
        ProfileEntity entity = new ProfileEntity();
        ProfileMasteryEntity masteryEntity = new ProfileMasteryEntity(entity, 1, 1);
        masteryEntity.setProfileMasterySpeEntities(Set.of(
                new ProfileMasterySpeEntity(1, masteryEntity)
        ));
        entity.setProfileMasteryEntity(masteryEntity);

        Profile model = createBaseModel();
        ProfileMastery profileMastery = new ProfileMastery(fixtures.masteries().getFirst(), 3);
        profileMastery.setMasterySpecializations(Set.of(fixtures.masterySpecializations().getFirst()));
        model.setProfileMastery(profileMastery);

        plugin.getSessionFactory().inTransaction(session -> {
            mapper.updateEntity(session, entity, model);
            session.persist(entity);
            session.flush();

            ProfileEntity fomDB = getFromDB(session, 1);

            assertEquals(1, fomDB.getProfileMasteryEntity().getMasteryId());
            assertEquals(3, fomDB.getProfileMasteryEntity().getLevel());
            assertEquals(1, fomDB.getProfileMasteryEntity().getProfileMasterySpeEntities().size());
            List<ProfileMasterySpeEntity> masterySpeEntities = new ArrayList<>(fomDB.getProfileMasteryEntity().getProfileMasterySpeEntities());
            assertEquals(masterySpeEntities.getFirst().getMasterySpecializationId(), fixtures.masterySpecializations().get(0).getId());
        });
    }

    @Test
    @DisplayName("Changing the Mastery resets the MasterySpecializations")
    void resetSpeOnMasteryChange() {
        ProfileEntity entity = new ProfileEntity();
        ProfileMasteryEntity masteryEntity = new ProfileMasteryEntity(entity, 1, 1);
        masteryEntity.setProfileMasterySpeEntities(Set.of(
                new ProfileMasterySpeEntity(1, masteryEntity)
        ));

        Profile model = createBaseModel();
        ProfileMastery mastery = new ProfileMastery(fixtures.masteries().get(1), 2);
        model.setProfileMastery(mastery);

        plugin.getSessionFactory().inTransaction(session -> {
            mapper.updateEntity(session, entity, model);
            session.persist(entity);
            session.flush();

            ProfileEntity fromDB = getFromDB(session, 1);

            assertEquals(0, fromDB.getProfileMasteryEntity().getProfileMasterySpeEntities().size());
            assertEquals(2, fromDB.getProfileMasteryEntity().getMasteryId());
            assertEquals(2, fromDB.getProfileMasteryEntity().getLevel());
        });
    }

    @Test
    @DisplayName("Updates an Entity's MasterySpecializations")
    void updateEntityMasterySpe() {
        ProfileEntity entity = createBaseEntity();
        ProfileMasteryEntity masteryEntity = new ProfileMasteryEntity(entity, 1, 1);
        masteryEntity.setProfileMasterySpeEntities(Set.of(
                new ProfileMasterySpeEntity(1, masteryEntity) //ID: 1
        ));
        entity.setProfileMasteryEntity(masteryEntity);

        Profile model = createBaseModel();
        ProfileMastery mastery = new ProfileMastery(fixtures.masteries().getFirst(), 1);
        mastery.setMasterySpecializations(Set.of(
                fixtures.masterySpecializations().get(1) //ID: 2
        ));
        model.setProfileMastery(mastery);

        plugin.getSessionFactory().inTransaction(session -> {
            mapper.updateEntity(session, entity, model);
            session.persist(entity);
            session.flush();

            ProfileEntity fromDB = getFromDB(session, 1);

            ProfileMasteryEntity me = fromDB.getProfileMasteryEntity();

            assertEquals(1, me.getMasteryId());
            assertEquals(1, me.getProfileMasterySpeEntities().size());
            assertTrue(me.getProfileMasterySpeEntities().contains(new ProfileMasterySpeEntity(2, me)));
            assertFalse(me.getProfileMasterySpeEntities().contains(new ProfileMasterySpeEntity(1, me)));
        });
    }

    @Test
    @DisplayName("Updates an Entity's PRSInteraction when there were none")
    void updateEntityPRSInteractionNone() {
        plugin.getSessionFactory().inTransaction(session -> {
            ProfileEntity entity = createBaseEntity();

            session.persist(entity);
            session.flush();

            Profile model = createBaseModel();
            model.setProfileRSInteractions(Set.of(
                    new ProfileRSInteraction(fixtures.resourceSpots().getFirst(), 0, LocalDateTime.now())
            ));

            mapper.updateEntity(session, entity, model);

            session.flush();

            Profile fromDB = mapper.toModel(getFromDB(session, 1));

            assertEquals(model, fromDB);
        });
    }

    @Test
    @DisplayName("Updates and Entity's PRSInteraction")
    void updateEntityPRSInteraction() {
        plugin.getSessionFactory().inTransaction(session -> {
            ResourceSpotEntity rsEntity = session.find(ResourceSpotEntity.class, 1);
            ProfileEntity entity = createBaseEntity();
            entity.setProfileRSInteractionEntities(Set.of(
                    new ProfileRSInteractionEntity(entity, rsEntity, 0, LocalDateTime.now())
            ));

            session.persist(entity);
            session.flush();


            session.flush();

            Profile model = createBaseModel();
            model.setProfileRSInteractions(Set.of(
                    new ProfileRSInteraction(fixtures.resourceSpots().getFirst(), 5, LocalDateTime.now()),
                    new ProfileRSInteraction(fixtures.resourceSpots().get(1), 0, LocalDateTime.now())
            ));

            mapper.updateEntity(session, entity, model);

            session.flush();

            Profile fromDB = mapper.toModel(getFromDB(session, 1));

            assertEquals(model, fromDB);
        });
    }

    @Test
    @DisplayName("Updates an Entity's owner")
    void updatesEntityOwner() {
        Profile model = createBaseModel();
        model.setUser(new User(1, "AUUIDString", "MinecraftName"));
        plugin.getSessionFactory().inTransaction(session -> {

            ProfileEntity profileEntity = createBaseEntity();
            profileEntity.setName("TestProfile");
            UserEntity userEntity = new UserEntity("AUUIDString", "MinecraftName");

            session.persist(profileEntity);
            session.persist(userEntity);

            session.flush();

            ProfileEntity base = session.find(ProfileEntity_._full_profile, 1);
            session.detach(base);
            ProfileEntity updated = session.find(ProfileEntity_._full_profile, 1);
            mapper.updateEntity(session, updated, model);
            session.detach(updated);

            assertThat(updated)
                    .usingRecursiveComparison()
                    .ignoringFields("user", "profileTraitEntities", "profileMasteryEntity", "profileRSInteractionEntities")
                    .isEqualTo(base);

            assertThat(base.getUser()).isNull();
            assertThat(updated.getUser()).isNotNull();
            assertThat(updated.getUser().getId()).isEqualTo(1);
        });
    }

    ProfileEntity getFromDB(Session session, Integer ID) {
        return session.createSelectionQuery("FROM ProfileEntity where ID = ?1", ProfileEntity.class)
                .setParameter(1, ID)
                .setHint("jakarta.persistence.fetchgraph", session.getEntityGraph("full-profile"))
                .getResultList()
                .getFirst();
    }

    ProfileEntity createBaseEntity() {
        ProfileEntity entity = new ProfileEntity();
        entity.setName("TestProfile");
        entity.setAge(100);
        entity.setDescription("Test Description");
        entity.setSpeciesId(fixtures.species().getFirst().id());

        return entity;
    }

    Profile createBaseModel() {
        return new Profile(
                1,
                "TestProfile",
                100,
                "Test Description",
                fixtures.species().getFirst()
        );
    }
}