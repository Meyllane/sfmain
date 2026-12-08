package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;

import java.util.Map;
import java.util.Objects;

public record Species(Integer id, String name) implements Identifiable {
    public static final String BY_NAME = "name";

    public Species(Integer id, String name) {
        this.id = Objects.requireNonNull(id, ErrorMessage.get("species.null_id"));
        this.name = Objects.requireNonNull(name, ErrorMessage.get("species.null_name"));
        if (this.name.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("species.empty_name"));
    }

    @Override
    public String toString() {
        return "Species[" +
                "id=" + id + ", " +
                "name=" + name + ']';
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Species species = (Species) o;
        return Objects.equals(id, species.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public static Species fromMap(Map<?, ?> config) {
        return new Species(
                (Integer) config.get("ID"),
                (String) config.get("name")
        );
    }
}
