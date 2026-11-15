package io.github.meyllane.sfmain.persistence.database.entities;

import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ProfileRSInteraction;
import io.github.meyllane.sfmain.application.models.ProfileTrait;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    public ProfileEntity() {
    }

    public ProfileEntity(String profileName, Integer speciesId) {
        name = profileName;
        speciesId = speciesId;
    }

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

    public List<String> getProfileTraitsName() {
        return profileTraitEntities.stream()
                .map(profileTraitEntity -> profileTraitEntity.getTraitId().getName())
                .toList();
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

    public UserEntity getUserEntity() {
        return user;
    }

    public Set<ProfileRSInteractionEntity> getProfileRSInteractionEntities() {
        return profileRSInteractionEntities;
    }

    public void setProfileTraitEntities(Set<ProfileTraitEntity> profileTraitEntities) {
        this.profileTraitEntities = profileTraitEntities;
    }

    public void setProfileRSInteractionEntities(Set<ProfileRSInteractionEntity> profileRSInteractionEntities) {
        this.profileRSInteractionEntities = profileRSInteractionEntities;
    }

    @Override
    public boolean equals(Object obj) {
        return obj.getClass() == this.getClass() && ((ProfileEntity) obj).id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public void syncFromDomain(Profile domain) {
        name = domain.getName();
        age = domain.getAge();
        description = domain.getDescription();
        speciesElement = domain.getSpeciesElement();

        if (profileMastery == null && domain.getProfileMastery() != null) {
            this.profileMastery = new ProfileMasteryEntity(this);
        }

        if (profileMastery != null) profileMastery.syncFromDomain(domain.getProfileMastery());

        syncProfileTrait(domain);
        syncProfileRSInteraction(domain);
    }

    protected void syncProfileTrait(Profile domain) {
        Map<Long, ProfileTrait> domainTraitMap = domain.getProfileTraits().stream()
                .collect(Collectors.toMap(ProfileTrait::getId, Function.identity()));

        this.profileTraitEntities.removeIf(entity -> !domainTraitMap.containsKey(entity.getId()));

        Map<Long, ProfileTraitEntity> entityMap = this.profileTraitEntities.stream()
                .collect(Collectors.toMap(ProfileTraitEntity::getId, Function.identity()));

        domainTraitMap.forEach((id, trait) -> {
            if (entityMap.containsKey(id)) {
                entityMap.get(id).setSpecialization(trait.getSpecialization());
            } else {
                this.profileTraitEntities.add(new ProfileTraitEntity(trait.getTrait(), trait.getSpecialization(), this));
            }
        });
    }

    protected void syncProfileRSInteraction(Profile domain) {
        Map<Integer, ProfileRSInteraction> domainMap = domain.getProfileRSInteractions().stream()
                .collect(Collectors.toMap(ProfileRSInteraction::getResourceSpotID, Function.identity()));

        this.profileRSInteractionEntities.removeIf(prs -> domainMap.containsKey(prs.getResourceSpotID()));

        Map<Integer, ProfileRSInteractionEntity> entityMap = this.profileRSInteractionEntities.stream()
                .collect(Collectors.toMap(ProfileRSInteractionEntity::getResourceSpotID, Function.identity()));

        domainMap.forEach((id, prs) -> {
            if (entityMap.containsKey(id)) {
                entityMap.get(id).syncFromDomain(prs);
            } else {
                this.profileRSInteractionEntities.add(new ProfileRSInteractionEntity(
                        this,
                        id,
                        prs.getNbInteraction(),
                        LocalDateTime.now()
                ));
            }
        });
    }

}
