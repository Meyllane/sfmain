package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "profile_mastery_specialization")
public class ProfileMasterySpeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    public Integer getId() {
        return id;
    }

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
}
