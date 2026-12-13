package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "profile_mastery")
public class ProfileMasteryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JoinColumn(name = "profile_ID")
    @OneToOne(fetch = FetchType.LAZY)
    private ProfileEntity profile;

    @Column(name = "mastery_ID")
    private Integer masteryId;

    @Column(name = "level")
    private int level;

    @OneToMany(mappedBy = ProfileMasterySpeEntity_.PROFILE_MASTERY_ENTITY, cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private Set<ProfileMasterySpeEntity> profileMasterySpeEntities = new HashSet<>();

    public ProfileMasteryEntity() {}

    public ProfileMasteryEntity(ProfileEntity profile) {
        this.profile = profile;
    }

    public ProfileMasteryEntity(ProfileEntity profile, Integer masteryId, int level) {
        this.profile = profile;
        this.masteryId = masteryId;
        this.level = level;
    }

    public Set<ProfileMasterySpeEntity> getProfileMasterySpeEntities() {
        return profileMasterySpeEntities;
    }

    public void setMasteryId(Integer masteryId) {
        this.masteryId = masteryId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setProfileMasterySpeEntities(Set<ProfileMasterySpeEntity> profileMasterySpeEntities) {
        this.profileMasterySpeEntities = new HashSet<>(profileMasterySpeEntities);
    }

    public Integer getId() {
        return id;
    }

    public ProfileEntity getProfile() {
        return profile;
    }

    public Integer getMasteryId() {
        return masteryId;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public boolean equals(Object obj) {
        return obj != null && obj.getClass() == this.getClass() && ((ProfileMasteryEntity) obj).id.equals(id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(masteryId, level);
    }
}
