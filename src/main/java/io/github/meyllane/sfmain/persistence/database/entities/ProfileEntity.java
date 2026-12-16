package io.github.meyllane.sfmain.persistence.database.entities;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@NamedEntityGraph(
        name = "full-profile",
        attributeNodes = {
                @NamedAttributeNode("profileTraitEntities"),
                @NamedAttributeNode("profileMasteryEntity"),
                @NamedAttributeNode("profileRSInteractionEntities")
        }
)
@Table(name = "profile")
public class ProfileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "age")
    private int age;

    @Column(name = "description")
    private String description;

    @Column(name = "species_ID")
    private Integer speciesId;

    @OneToMany(mappedBy = ProfileTraitEntity_.PROFILE, cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, orphanRemoval = true)
    private Set<ProfileTraitEntity> profileTraitEntities = new HashSet<>();

    @OneToOne(mappedBy = ProfileMasteryEntity_.PROFILE, cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private ProfileMasteryEntity profileMasteryEntity;

    @OneToMany(mappedBy = ProfileRSInteractionEntity_.PROFILE, cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, orphanRemoval = true)
    private Set<ProfileRSInteractionEntity> profileRSInteractionEntities = new HashSet<>();

    @JoinColumn(name = "user_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private UserEntity user;

    public ProfileEntity() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<ProfileTraitEntity> getProfileTraits() {
        return profileTraitEntities;
    }

    public Integer getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Integer speciesId) {
        this.speciesId = speciesId;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public Set<ProfileTraitEntity> getProfileTraitEntities() {
        return profileTraitEntities;
    }

    public ProfileMasteryEntity getProfileMasteryEntity() {
        return profileMasteryEntity;
    }

    public Set<ProfileRSInteractionEntity> getProfileRSInteractionEntities() {
        return profileRSInteractionEntities;
    }

    public void setProfileTraitEntities(Set<ProfileTraitEntity> profileTraitEntities) {
        this.profileTraitEntities = new HashSet<>(profileTraitEntities);
    }

    public void setProfileRSInteractionEntities(Set<ProfileRSInteractionEntity> profileRSInteractionEntities) {
        this.profileRSInteractionEntities = new HashSet<>(profileRSInteractionEntities);
    }

    public void setProfileMasteryEntity(ProfileMasteryEntity profileMasteryEntity) {
        this.profileMasteryEntity = profileMasteryEntity;
    }

    public UserEntity getUser() {
        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ProfileEntity entity)) return false;
        return age == entity.age && Objects.equals(name, entity.name) && Objects.equals(description, entity.description) && Objects.equals(speciesId, entity.speciesId) && Objects.equals(profileTraitEntities, entity.profileTraitEntities) && Objects.equals(profileMasteryEntity, entity.profileMasteryEntity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age, description, speciesId, profileTraitEntities, profileMasteryEntity);
    }
}
