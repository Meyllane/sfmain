package io.github.meyllane.sfmain.application.mappers;

import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Species;
import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.application.models.*;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.*;
import jakarta.persistence.EntityManager;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ProfileMapper implements Mapper<ProfileEntity, Profile>{
    private final GlobalRegistry globalRegistry;

    public ProfileMapper(GlobalRegistry globalRegistry) {
        this.globalRegistry = globalRegistry;
    }

    public Profile toModel(ProfileEntity entity) {
        Species species = globalRegistry.get(Species.class).get(entity.getSpeciesId());
        if (species == null)
            throw new IllegalArgumentException(String.format(
                    ErrorMessage.get("registry.species.unknown_id"),
                    entity.getSpeciesId()
            ));

        Profile model = new Profile(entity.getId(), entity.getName(), entity.getAge(), entity.getDescription(), species);
        extractProfileTraits(entity, model);
        extractProfileMastery(entity, model);
        extractProfileRSInteraction(entity, model);

        return model;
    }

    private void extractProfileMastery(ProfileEntity entity, Profile model) {
        ProfileMasteryEntity masteryEntity = entity.getProfileMasteryEntity();

        if (masteryEntity == null) return;

        Mastery mastery = globalRegistry.get(Mastery.class).get(masteryEntity.getMasteryId());

        if (mastery == null)
            throw new IllegalArgumentException(String.format(
                    ErrorMessage.get("registry.mastery.unknown_id"),
                    masteryEntity.getMasteryId()
            ));

        model.setProfileMastery(new ProfileMastery(mastery, entity.getProfileMasteryEntity().getLevel()));

        //Handling ProfileMasterySpes
        Set<MasterySpecialization> masterySpe = entity.getProfileMasteryEntity().getProfileMasterySpeEntities().stream()
                .map(s -> {
                    MasterySpecialization spe = globalRegistry.get(MasterySpecialization.class).get(s.getMasterySpecializationId());
                    if (spe == null)
                        throw new IllegalArgumentException(String.format(
                                ErrorMessage.get("registry.mastery_spe.unknown_id"),
                                s.getMasterySpecializationId()
                        ));
                    return spe;
                })
                .collect(Collectors.toSet());

        model.getProfileMastery().setMasterySpecializations(masterySpe);
    }

    private void extractProfileTraits(ProfileEntity entity, Profile model) {
        Set<ProfileTrait> profileTraits = entity.getProfileTraitEntities()
                .stream()
                .map(p -> {
                    Trait trait = globalRegistry.get(Trait.class).get(p.getTraitId());
                    if (trait == null)
                        throw new IllegalArgumentException(String.format(
                                ErrorMessage.get("registry.trait.unknown_id"),
                                p.getTraitId()
                        ));
                    return new ProfileTrait(
                            trait,
                            p.getSpecialization()
                    );
                })
                .collect(Collectors.toSet());

        model.setProfileTraits(profileTraits);
    }

    private void extractProfileRSInteraction(ProfileEntity entity, Profile model) {
        Set<ProfileRSInteraction> interactions = entity.getProfileRSInteractionEntities().stream()
                .map(rs -> new ProfileRSInteraction(
                        globalRegistry.get(ResourceSpot.class).get(rs.getResourceSpotEntity().getId()),
                        rs.getNbInteraction(),
                        rs.getLastInteractionDate())
                )
                .collect(Collectors.toSet());

        model.setProfileRSInteractions(interactions);
    }

    public void updateEntity(EntityManager em, ProfileEntity entity, Profile model) {
        entity.setName(model.getName());
        entity.setAge(model.getAge());
        entity.setDescription(model.getDescription());
        entity.setSpeciesId(model.getSpecies().id());

        updateProfileTraitEntities(entity, model);
        updateProfileMastery(entity, model);
        updateProfileRSInteractionEntities(entity, model, em);

        if (model.getUser() != null) {
            entity.setUser(em.getReference(UserEntity.class, model.getUser().getId()));
        } else {
            entity.setUser(null);
        }
    }

    private void updateProfileMastery(ProfileEntity entity, Profile model) {
        if (model.getProfileMastery() == null) return;

        if (entity.getProfileMasteryEntity() == null) {
            entity.setProfileMasteryEntity(new ProfileMasteryEntity(
                    entity,
                    model.getProfileMastery().getMastery().getId(),
                    model.getProfileMastery().getLevel())
            );
            return;
        }

        ProfileMasteryEntity profileMasteryEntity = entity.getProfileMasteryEntity();

        if (!Objects.equals(profileMasteryEntity.getMasteryId(), model.getProfileMastery().getMastery().getId())) {
            profileMasteryEntity.getProfileMasterySpeEntities().clear();
        } else {
            Map<Integer, MasterySpecialization> wanted = model.getProfileMastery().getMasterySpecializations().stream()
                            .collect(Collectors.toMap(MasterySpecialization::getId, Function.identity()));

            Set<ProfileMasterySpeEntity> spes = entity.getProfileMasteryEntity().getProfileMasterySpeEntities();

            spes.removeIf(spe -> !wanted.containsKey(spe.getMasterySpecializationId()));

            Map<Integer, ProfileMasterySpeEntity> existing = spes.stream()
                            .collect(Collectors.toMap(ProfileMasterySpeEntity::getMasterySpecializationId, Function.identity()));

            wanted.forEach((key, value) -> {
                if (!existing.containsKey(key))
                    spes.add(new ProfileMasterySpeEntity(value.id(), profileMasteryEntity));
            });
        }

        profileMasteryEntity.setMasteryId(model.getProfileMastery().getMastery().getId());
        profileMasteryEntity.setLevel(model.getProfileMastery().getLevel());
    }

    private void updateProfileTraitEntities(ProfileEntity entity, Profile model) {
        Map<Integer, ProfileTrait> wanted = model.getProfileTraits().stream()
                .collect(Collectors.toMap(p -> p.getTrait().getId(), Function.identity()));

        Set<ProfileTraitEntity> traits = entity.getProfileTraitEntities();

        traits.removeIf(pt -> !wanted.containsKey(pt.getTraitId()));

        Map<Integer, ProfileTraitEntity> existing = traits.stream()
                .collect(Collectors.toMap(ProfileTraitEntity::getTraitId, Function.identity()));

        wanted.forEach((traitId, value) -> {
            ProfileTraitEntity current = existing.get(traitId);
            if (current != null) {
                current.setSpecialization(value.getSpecialization());
            } else {
                traits.add(new ProfileTraitEntity(traitId, value.getSpecialization(), entity));
            }
        });
    }

    private void updateProfileRSInteractionEntities(ProfileEntity entity, Profile model, EntityManager em) {
        Map<Integer, ProfileRSInteraction> wanted = model.getProfileRSInteractions().stream()
                .collect(Collectors.toMap(rs -> rs.getResourceSpot().getId(), Function.identity()));

        Map<Integer, ProfileRSInteractionEntity> existing = entity.getProfileRSInteractionEntities().stream()
                .collect(Collectors.toMap(rs -> rs.getResourceSpotEntity().getId(), Function.identity()));

        wanted.forEach((key, value) -> {
            if (existing.containsKey(key)) {
                ProfileRSInteractionEntity prs = existing.get(key);
                prs.setNbInteraction(value.getNbInteraction());
                prs.setLastInteractionDate(value.getLastInteractionDate());
            } else {
                existing.put(value.getResourceSpot().getId(), new ProfileRSInteractionEntity(
                        entity,
                        em.getReference(ResourceSpotEntity.class, value.getResourceSpot().getId()),
                        value.getNbInteraction(),
                        value.getLastInteractionDate()
                ));
            }
        });
    }
}
