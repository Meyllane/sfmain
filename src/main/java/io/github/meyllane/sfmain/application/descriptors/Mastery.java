package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Mastery implements Identifiable {
    public static final String BY_NAME = "name";

    private final Integer id;
    private final String name;
    private Set<MasterySpecialization> specializations = new HashSet<>();

    public Mastery(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<MasterySpecialization> getSpecializations() {
        return specializations;
    }

    public void setSpecializations(Set<MasterySpecialization> specializations) {
        this.specializations = specializations;
    }

    public boolean hasSpecialization(MasterySpecialization masterySpecialization) {
        return specializations.contains(masterySpecialization);
    }
}
