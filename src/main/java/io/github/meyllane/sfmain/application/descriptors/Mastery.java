package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;

import java.util.*;
import java.util.stream.Collectors;

public final class Mastery implements Identifiable {
    public static final String BY_NAME = "name";

    private final Integer id;
    private final String name;
    private Set<MasterySpecialization> specializations = new HashSet<>();

    public Mastery(Integer id, String name) {
        this.id = Objects.requireNonNull(id, ErrorMessage.get("mastery.null_id"));
        this.name = Objects.requireNonNull(name, ErrorMessage.get("mastery.null_name"));
        if (this.name.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("mastery.empty_name"));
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

        if (config.get("spe") == null)
            throw new NullPointerException(ErrorMessage.get("mastery.null_spe"));

        List<Integer> speIds = (List<Integer>) config.get("spe");
        if (speIds.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("mastery.empty_spe"));

        Set<MasterySpecialization> masterySpecializations = speIds
                .stream()
                .map(id -> {
                    MasterySpecialization spe = globalRegistry.get(MasterySpecialization.class).get(id);
                    if (spe == null)
                        throw new IllegalArgumentException(ErrorMessage.get("mastery.unknown_spe_id"));
                    return spe;
                })
                .collect(Collectors.toSet());

        mastery.setSpecializations(masterySpecializations);
        return mastery;
    }
}
