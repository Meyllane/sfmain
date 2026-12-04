package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;

import java.util.Map;
import java.util.Objects;

public record Quality(
        Integer id,
        String name,
        Integer value,
        String colorHex
) implements Identifiable {
    public static final String BY_NAME = "name";
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Quality quality = (Quality) o;
        return Objects.equals(id, quality.id)
                && Objects.equals(name, quality.name)
                && Objects.equals(value, quality.value)
                && Objects.equals(colorHex, quality.colorHex);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, value);
    }

    @Override
    public Integer getId() {
        return id;
    }

    public static Quality fromMap(Map<?, ?> config) {
        return new Quality(
                (Integer) config.get("ID"),
                (String) config.get("name"),
                (Integer) config.get("value"),
                (String) config.get("color")
        );
    }
}
