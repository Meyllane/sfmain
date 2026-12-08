package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.Objects;

public record MasterySpecialization(Integer id, String name) implements Identifiable {
    public static final String BY_NAME = "name";

    public MasterySpecialization(Integer id, String name) {
        this.id = Objects.requireNonNull(id, ErrorMessage.get("mastery_spe.null_id"));
        this.name = Objects.requireNonNull(name, ErrorMessage.get("mastery_spe.null_name"));
        if (this.name.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("mastery_spe.empty_name"));
    }

    @Override
    public boolean equals(Object obj) {
        return obj.getClass() == this.getClass()
                && Objects.equals(((MasterySpecialization) obj).id, this.id)
                && Objects.equals(((MasterySpecialization) obj).name, this.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.name);
    }

    @Override
    public @NonNull String toString() {
        return "MasterySpecialization(" + this.id + " " + this.name + ")";
    }

    @Override
    public Integer getId() {
        return id;
    }

    public static MasterySpecialization fromMap(Map<?,?> config) {
        return new MasterySpecialization(
                (Integer) config.get("ID"),
                (String) config.get("name")
        );
    }
}
