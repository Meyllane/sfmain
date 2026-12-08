package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.Objects;

public final class Trait implements Identifiable {
    public static final String BY_NAME = "name";

    private final Integer id;
    private final String name;
    private final String description;

    public Trait(Integer id, String name, String description) {
        this.id = Objects.requireNonNull(id, ErrorMessage.get("trait.null_id"));

        this.name = Objects.requireNonNull(name, ErrorMessage.get("trait.null_name"));
        if (this.name.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("trait.empty_name"));

        this.description = Objects.requireNonNull(description, ErrorMessage.get("trait.null_description"));
        if (this.description.isEmpty())
            throw new IllegalArgumentException(ErrorMessage.get("trait.empty_description"));
    }

    @Override
    public boolean equals(Object obj) {
        return obj.getClass() == this.getClass()
                && Objects.equals(((Trait) obj).id, this.id)
                && Objects.equals(((Trait) obj).name, this.name)
                && Objects.equals(((Trait) obj).description, this.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.name, this.description);
    }

    @Override
    public @NonNull String toString() {
        return "Trait(ID: " + this.id + ", Name: " + this.name + ")";
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static Trait fromMap(Map<?, ?> config) {
        return new Trait(
                (Integer) config.get("ID"),
                (String) config.get("name"),
                (String) config.get("description")
        );
    }

}
