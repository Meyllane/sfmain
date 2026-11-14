package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import jakarta.persistence.Id;

import java.util.Objects;

public record Quality(
        Integer id,
        String name,
        Integer value,
        Integer baseDurability
) implements Identifiable {
    public static final String BY_NAME = "name";
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Quality quality = (Quality) o;
        return Objects.equals(id, quality.id)
                && Objects.equals(name, quality.name)
                && Objects.equals(value, quality.value)
                && Objects.equals(baseDurability, quality.baseDurability);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, value, baseDurability);
    }

    @Override
    public Integer getId() {
        return id;
    }
}
