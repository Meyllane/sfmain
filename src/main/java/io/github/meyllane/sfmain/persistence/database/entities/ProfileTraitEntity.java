package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "profile_trait")
public class ProfileTraitEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "profile_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private ProfileEntity profile;

    @Column(name = "trait_ID")
    private Integer traitId;

    @Column(name = "trait_specialization")
    private String specialization;

    public ProfileTraitEntity() {}

    public ProfileTraitEntity(Integer traitId, String specialization, ProfileEntity profile) {
        this.traitId = traitId;
        this.specialization = specialization;
        this.profile = profile;
    }

    public Long getId() {
        return id;
    }

    public Integer getTraitId() {
        return traitId;
    }

    public ProfileEntity getProfile() {
        return profile;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setProfile(ProfileEntity profile) {
        this.profile = profile;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ProfileTraitEntity that)) return false;
        return Objects.equals(traitId, that.traitId) && Objects.equals(specialization, that.specialization);
    }

    @Override
    public int hashCode() {
        return Objects.hash(traitId, specialization);
    }
}
