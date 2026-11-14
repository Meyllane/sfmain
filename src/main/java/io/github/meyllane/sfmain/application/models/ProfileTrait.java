package io.github.meyllane.sfmain.application.models;

import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileTraitEntity;

public class ProfileTrait implements Identifiable {
    private Integer id;
    private final Trait trait;
    private String specialization;

    public ProfileTrait(Trait trait, String specialization) {
        this.trait = trait;
        this.specialization = specialization;
    }

    public ProfileTrait(Integer id, Trait trait, String specialization) {
        this.id = id;
        this.trait = trait;
        this.specialization = specialization;
    }

    public Trait getTrait() {
        return trait;
    }

    public Integer getId() {
        return id;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return String.format("%s [%s]", this.trait.getName(), this.specialization);
    }

    @Override
    public boolean equals(Object obj) {
        return obj.getClass() == this.getClass() &&
                ((ProfileTrait) obj).trait.equals(this.trait) && ((ProfileTrait) obj).specialization.equals(this.specialization);
    }

    @Override
    public int hashCode() {
        return trait.hashCode();
    }
}
