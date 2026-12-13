package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "profile_mastery_specialization")
public class ProfileMasterySpeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    public Integer getId() {
        return id;
    }

    @JoinColumn(name = "profile_mastery_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private ProfileMasteryEntity profileMasteryEntity;

    @Column(name = "specialization_ID")
    private Integer masterySpecializationId;

    public ProfileMasterySpeEntity() { }

    public ProfileMasterySpeEntity(Integer masterySpecializationId, ProfileMasteryEntity profileMasteryEntity) {
        this.masterySpecializationId = masterySpecializationId;
        this.profileMasteryEntity = profileMasteryEntity;
    }

    public Integer getMasterySpecializationId() {
        return masterySpecializationId;
    }

    public void setProfileMasteryEntity(ProfileMasteryEntity profileMasteryEntity) {
        this.profileMasteryEntity = profileMasteryEntity;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ProfileMasterySpeEntity speEntity)) return false;
        return Objects.equals(profileMasteryEntity, speEntity.profileMasteryEntity) && Objects.equals(masterySpecializationId, speEntity.masterySpecializationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(profileMasteryEntity, masterySpecializationId);
    }
}
