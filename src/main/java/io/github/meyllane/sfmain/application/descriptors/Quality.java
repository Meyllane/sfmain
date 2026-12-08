package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;

import java.util.Map;
import java.util.Objects;

public record Quality(
        Integer id,
        String name,
        Integer value,
        String hexColor
) implements Identifiable {
    public static final String BY_NAME = "name";

    public Quality(Integer id, String name, Integer value, String hexColor) {
        this.id = Objects.requireNonNull(id, ErrorMessage.get("quality.null_id"));
        this.value = Objects.requireNonNull(value, ErrorMessage.get("quality.null_value"));

        this.name = Objects.requireNonNull(name, ErrorMessage.get("quality.null_name"));
        if (name.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("quality.empty_name"));

        this.hexColor  = Objects.requireNonNull(hexColor, ErrorMessage.get("quality.null_hex_color"));
        if (!hexColor.startsWith("#") || hexColor.length() != 7)
            throw new IllegalArgumentException(ErrorMessage.get("quality.invalid_hex_color_format"));
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Quality quality = (Quality) o;
        return Objects.equals(id, quality.id)
                && Objects.equals(name, quality.name)
                && Objects.equals(value, quality.value)
                && Objects.equals(hexColor, quality.hexColor);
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
                (String) config.get("hexColor")
        );
    }
}
