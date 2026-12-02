package io.github.meyllane.sfmain.application.mappers;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import jakarta.persistence.EntityManager;
import org.bukkit.Location;
import org.bukkit.Server;

import java.util.UUID;

public class ResourceSpotMapper implements Mapper<ResourceSpotEntity, ResourceSpot>{
    private final GlobalRegistry globalRegistry;
    private final Server server;

    public ResourceSpotMapper(GlobalRegistry globalRegistry, Server server) {
        this.globalRegistry = globalRegistry;
        this.server = server;
    }

    public ResourceSpot toModel(ResourceSpotEntity entity) {
        Location location = new Location(
                server.getWorld(UUID.fromString(entity.getWorldUUID())),
                entity.getxCoord(),
                entity.getyCoord(),
                entity.getzCoord()
        );

        return new ResourceSpot(
                entity.getId(),
                entity.getName(),
                location,
                globalRegistry.get(CustomItemTemplate.class).get(entity.getCustomItemTemplateId()),
                entity.getMaxInteraction(),
                globalRegistry.get(Quality.class).get(entity.getQualityId()),
                globalRegistry.get(MasterySpecialization.class).get(entity.getMasterySpecializationId())
        );
    }

    public void updateEntity(EntityManager em, ResourceSpotEntity entity, ResourceSpot model) {
        entity.setName(model.getName());
        entity.setLocation(model.getLocation());
        entity.setCustomItemTemplateId(model.getItemTemplate().getId());
        entity.setMaxInteraction(model.getMaxInteraction());
        entity.setQualityId(model.getQuality().id());
        entity.setMasterySpecializationId(model.getMasterySpecialization().id());
    }
}
