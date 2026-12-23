package io.github.meyllane.sfmain.application.models;

import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.descriptors.Species;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class Profile implements Identifiable {
    public static final String BY_NAME = "name";

    private Integer id;
    private String name;
    private int age;
    private String description;
    private Species species;
    private Set<ProfileTrait> profileTraits = new HashSet<>();
    private ProfileMastery profileMastery;
    private User user;
    private Set<ProfileRSInteraction> profileRSInteractions = new HashSet<>();

    public Profile(Integer id, String name, int age, String description, Species species) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.description = description;
        this.species = species;
    }

    public Profile(String name, Species species)  {
        this.name = name;
        this.species = species;
        this.age = 0;
        this.description = "";
    }

    public Profile(String name) {
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getDescription() {
        return description;
    }

    public Species getSpecies() {
        return species;
    }

    public Set<ProfileTrait> getProfileTraits() {
        return profileTraits;
    }

    public ProfileMastery getProfileMastery() {
        return profileMastery;
    }

    public User getUser() {
        return user;
    }

    public List<String> getProfileTraitsName() {
        return this.getProfileTraits().stream()
                .map(p -> p.getTrait().getName())
                .toList();
    }

    public Set<ProfileRSInteraction> getProfileRSInteractions() {
        return profileRSInteractions;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setProfileTraits(Set<ProfileTrait> traits) {
        profileTraits = new HashSet<>(traits);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSpecies(Species species) {
        this.species = species;
    }

    public void setProfileRSInteractions(Set<ProfileRSInteraction> profileRSInteractions) {
        this.profileRSInteractions = new HashSet<>(profileRSInteractions);
    }

    public void addProfileRSInteraction(ProfileRSInteraction prs) {
        if (!this.profileRSInteractions.add(prs)) {
            throw new IllegalArgumentException(ErrorMessage.get("profile.duplicate_prs"));
        }
    }

    public void setProfileMastery(ProfileMastery profileMastery) {
        this.profileMastery = profileMastery;
    }

    public void addProfileTrait(ProfileTrait profileTrait) {
        if (!profileTraits.add(profileTrait)) {
            throw new SFException(ErrorMessage.get("profile.duplicate_trait"));
        }
    }

    public void removeProfileTrait(ProfileTrait profileTrait) {
        if (!profileTraits.remove(profileTrait)) {
            throw new SFException(ErrorMessage.get("profile.missing_trait"));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Profile profile)) return false;
        return Objects.equals(id, profile.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
