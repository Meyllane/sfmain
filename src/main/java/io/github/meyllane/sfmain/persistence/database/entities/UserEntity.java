package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.NaturalId;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "plugin_user")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "minecraft_UUID", unique = true)
    private String minecraftUUID;

    @Column(name = "minecraft_name")
    private String minecraftName;

    @OneToMany(mappedBy = ProfileEntity_.USER, cascade = {CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ProfileEntity> profiles = new HashSet<>();

    @JoinColumn(name = "active_profile_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private ProfileEntity activeProfile;

    public UserEntity() {}

    public UserEntity(String minecraftUUID, String minecraftName) {
        this.minecraftUUID = minecraftUUID;
        this.minecraftName = minecraftName;
    }

    public UserEntity(Integer id, String minecraftUUID, String minecraftName) {
        this.id = id;
        this.minecraftUUID = minecraftUUID;
        this.minecraftName = minecraftName;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public String getMinecraftUUID() {
        return minecraftUUID;
    }

    public String getMinecraftName() {
        return minecraftName;
    }

    public ProfileEntity getActiveProfile() {
        return activeProfile;
    }

    public void setMinecraftUUID(String minecraftUUID) {
        this.minecraftUUID = minecraftUUID;
    }

    public void setMinecraftName(String minecraftName) {
        this.minecraftName = minecraftName;
    }

    public Collection<ProfileEntity> getProfiles() {
        return profiles;
    }

    public void addProfile(ProfileEntity profile) {
        profiles.add(profile);
        profile.setUser(this);
    }

    public void removeProfile(ProfileEntity profile) {
        profiles.removeIf(profileEntity -> profileEntity.equals(profile));
        profile.setUser(null);
    }

    public void setActiveProfile(ProfileEntity activeProfile) {
        this.activeProfile = activeProfile;
    }
}
