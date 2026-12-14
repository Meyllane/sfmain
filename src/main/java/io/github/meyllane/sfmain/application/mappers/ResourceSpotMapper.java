package io.github.meyllane.sfmain.application.mappers;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import jakarta.persistence.EntityManager;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;

import java.util.UUID;

public class ResourceSpotMapper implements Mapper<ResourceSpotEntity, ResourceSpot>{
    private final GlobalRegistry globalRegistry;
    private final Server server;

    public ResourceSpotMapper(GlobalRegistry globalRegistry, Server server) {
        this.globalRegistry = globalRegistry;
        this.server = server;
    }

    public ResourceSpot toModel(ResourceSpotEntity entity) {
        if (entity.getWorldUUID() == null || entity.getWorldUUID().isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("resource_spot.mapper.invalid_world_uuid"));

        World world = server.getWorld(UUID.fromString(entity.getWorldUUID()));

        if (world == null)
            throw new IllegalArgumentException(ErrorMessage.get("resource_spot.mapper.unknow_world"));

        Location location = new Location(
                world,
                entity.getxCoord(),
                entity.getyCoord(),
                entity.getzCoord()
        );

        CustomItemTemplate template = entity.getCustomItemTemplateId() == null ?
                null :
                globalRegistry.get(CustomItemTemplate.class).get(entity.getCustomItemTemplateId());

        Quality quality = entity.getQualityId() == null ?
                null :
                globalRegistry.get(Quality.class).get(entity.getQualityId());

        MasterySpecialization spe = entity.getMasterySpecializationId() == null ?
                null :
                globalRegistry.get(MasterySpecialization.class).get(entity.getMasterySpecializationId());

        return new ResourceSpot(
                entity.getId(),
                entity.getName(),
                location,
                template,
                entity.getMaxInteraction(),
                quality,
                spe
        );
    }

    public void updateEntity(EntityManager em, ResourceSpotEntity entity, ResourceSpot model) {
        entity.setName(model.getName());
        entity.setLocation(model.getLocation());
        entity.setCustomItemTemplateId(model.getItemTemplate() == null ? null : model.getItemTemplate().getId());
        entity.setMaxInteraction(model.getMaxInteraction());
        entity.setQualityId(model.getQuality() == null ? null : model.getQuality().id());
        entity.setMasterySpecializationId(model.getMasterySpecialization() == null ? null : model.getMasterySpecialization().id());
    }
}
