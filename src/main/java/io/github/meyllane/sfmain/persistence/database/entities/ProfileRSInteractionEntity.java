package io.github.meyllane.sfmain.persistence.database.entities;

import io.github.meyllane.sfmain.application.models.ProfileRSInteraction;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity()
@Table(name = "profile_resource_spot_interaction")
public class ProfileRSInteractionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JoinColumn(name = "profile_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private ProfileEntity profile;

    @ManyToOne(fetch = FetchType.LAZY)
    private ResourceSpotEntity resourceSpotEntity;

    @Column(name = "nb_interaction")
    private int nbInteraction;

    @Column(name = "last_interaction_date")
    private LocalDateTime lastInteractionDate;

    public ProfileRSInteractionEntity() {
    }

    public ProfileRSInteractionEntity(ProfileEntity profile, ResourceSpotEntity resourceSpotEntity, int nbInteraction, LocalDateTime lastInteractionDate) {
        this.profile = profile;
        this.resourceSpotEntity = resourceSpotEntity;
        this.nbInteraction = nbInteraction;
        this.lastInteractionDate = lastInteractionDate;
    }

    public Integer getId() {
        return id;
    }

    public ProfileEntity getProfile() {
        return profile;
    }

    public int getNbInteraction() {
        return nbInteraction;
    }

    public LocalDateTime getLastInteractionDate() {
        return lastInteractionDate;
    }

    public ResourceSpotEntity getResourceSpotEntity() {
        return resourceSpotEntity;
    }

    public void setProfile(ProfileEntity profile) {
        this.profile = profile;
    }

    public void setNbInteraction(int nbInteraction) {
        this.nbInteraction = nbInteraction;
    }

    public void setLastInteractionDate(LocalDateTime lastInteractionDate) {
        this.lastInteractionDate = lastInteractionDate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProfileRSInteractionEntity that = (ProfileRSInteractionEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
