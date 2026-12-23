package io.github.meyllane.sfmain.application.mappers;

import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import jakarta.persistence.EntityManager;

import java.util.Set;
import java.util.stream.Collectors;

public class UserMapper implements Mapper<UserEntity, User>{
    private final Registry<Profile> profileRegistry;

    public UserMapper(Registry<Profile> profileRegistry) {
        this.profileRegistry = profileRegistry;
    }

    public User toModel(UserEntity entity) {
        User user = new User(entity.getId(), entity.getMinecraftUUID(), entity.getMinecraftName());

        if (entity.getActiveProfile() != null) {
            Profile activeProfile = profileRegistry.get(entity.getActiveProfile().getId());
            if (activeProfile == null)
                throw new IllegalArgumentException(String.format(
                        ErrorMessage.get("registry.profile.unknown_id"),
                        entity.getActiveProfile().getId()
                ));
            user.setActiveProfile(activeProfile);
        }

        Set<Profile> profiles = entity.getProfiles().stream()
                .map(pe -> {
                    Profile profile = profileRegistry.get(pe.getId());
                    if (profile == null)
                        throw new IllegalArgumentException(String.format(
                                ErrorMessage.get("registry.profile.unknown_id"),
                                pe.getId()
                        ));
                    profile.setUser(user);
                    return profile;
                })
                .collect(Collectors.toSet());
        user.setProfiles(profiles);

        return user;
    }

    public void updateEntity(EntityManager em, UserEntity entity, User model) {
        entity.setMinecraftUUID(model.getMinecraftUUID());
        entity.setMinecraftName(model.getMinecraftName());
        if (model.getActiveProfile() != null) {
            entity.setActiveProfile(em.getReference(ProfileEntity.class, model.getActiveProfile().getId()));
        } else {
            entity.setActiveProfile(null);
        }
    }
}
