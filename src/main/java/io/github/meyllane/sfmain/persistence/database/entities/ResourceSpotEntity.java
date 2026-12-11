package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;
import org.bukkit.Location;

import java.util.Set;

@Entity
@Table(name = "resource_spot")
public class ResourceSpotEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "x_coord")
    private Integer xCoord;

    @Column(name = "y_coord")
    private Integer yCoord;

    @Column(name = "z_coord")
    private Integer zCoord;

    @Column(name = "world_UUID")
    private String worldUUID;

    @Column(name = "custom_item_id")
    private Integer customItemTemplateId;

    @Column(name = "quality_ID")
    private Integer qualityId;

    @Column(name = "max_interaction")
    private Integer maxInteraction;

    @Column(name = "mastery_specialization_id")
    private Integer masterySpecializationId;

    @OneToMany(mappedBy = ProfileRSInteractionEntity_.RESOURCE_SPOT_ENTITY, cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, orphanRemoval = true)
    private Set<ProfileRSInteractionEntity> profileRSInteractionEntities;

    public ResourceSpotEntity() {}

    public ResourceSpotEntity(Integer id) {
        this.id = id;
    }

    public ResourceSpotEntity(String name, Integer xCoord, Integer yCoord, Integer zCoord, String worldUUID,
                              Integer customItemId, Integer qualityId, Integer maxInteraction, Integer masterySpecializationId) {
        this.name = name;
        this.xCoord = xCoord;
        this.yCoord = yCoord;
        this.zCoord = zCoord;
        this.worldUUID = worldUUID;
        this.customItemTemplateId = customItemId;
        this.qualityId = qualityId;
        this.maxInteraction = maxInteraction;
        this.masterySpecializationId = masterySpecializationId;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getxCoord() {
        return xCoord;
    }

    public Integer getyCoord() {
        return yCoord;
    }

    public Integer getzCoord() {
        return zCoord;
    }

    public String getWorldUUID() {
        return worldUUID;
    }

    public Integer getCustomItemTemplateId() {
        return customItemTemplateId;
    }

    public Integer getMaxInteraction() {
        return maxInteraction;
    }

    public Integer getMasterySpecializationId() {
        return masterySpecializationId;
    }

    public Integer getQualityId() {
        return qualityId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLocation(Location location) {
        this.worldUUID = location.getWorld().getUID().toString();
        this.xCoord = location.getBlockX();
        this.yCoord = location.getBlockY();
        this.zCoord = location.getBlockZ();
    }

    public void setCustomItemTemplateId(Integer customItemTemplateId) {
        this.customItemTemplateId = customItemTemplateId;
    }

    public void setMaxInteraction(Integer maxInteraction) {
        this.maxInteraction = maxInteraction;
    }

    public void setMasterySpecializationId(Integer masterySpecializationId) {
        this.masterySpecializationId = masterySpecializationId;
    }

    public void setQualityId(Integer qualityId) {
        this.qualityId = qualityId;
    }
}
