package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.utils.Identifiable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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

    public static Mastery fromMap(Map<?, ?> config, GlobalRegistry globalRegistry) {
        Mastery mastery = new Mastery(
                (Integer) config.get("ID"),
                (String) config.get("name")
        );

        Set<MasterySpecialization> masterySpecializations = ((List<Integer>) config.get("spe"))
                .stream()
                .map(id -> globalRegistry.get(MasterySpecialization.class).get(id))
                .collect(Collectors.toSet());

        mastery.setSpecializations(masterySpecializations);
        return mastery;
    }
}
