package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {
    private Registry<Trait> registry;
    private final Index<String, Trait> index = new Index<>(Trait::getName);
    private final Trait trait = new Trait(1, "testName", "testDesc");
    private final Trait trait2 = new Trait(2, "testNameTwo", "testDescTwo");

    @BeforeEach
    void setup() {
        registry = new Registry<>("trait");
    }
    @Test
    @DisplayName("Register an Index and get from it")
    void addIndexAndGet() {
        registry.addIndex(Trait.BY_NAME, index);
        registry.register(trait);

        assertEquals(registry.get(Trait.BY_NAME, trait.getName()), trait);
    }

    @Test
    @DisplayName("Fail when Index label already exists")
    void failDuplicateIndexLabel() {
        registry.addIndex(Trait.BY_NAME, index);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> registry.addIndex(Trait.BY_NAME, index));

        assertEquals(
                exception.getMessage(),
                String.format(ErrorMessage.get("registry.duplicate_index_label"),
                        "trait", Trait.BY_NAME)
        );
    }

    @Test
    @DisplayName("Fail when an object is already stored with the same ID")
    void failDuplicateID() {
        registry.register(trait);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> registry.register(trait));

        assertEquals(exception.getMessage(), String.format(ErrorMessage.get("registry.duplicate_id_key"), "trait", trait.getId()));
    }

    @Test
    @DisplayName("Get by ID")
    void getByID() {
        registry.register(trait);

        assertEquals(registry.get(trait.getId()), trait);
    }

    @Test
    @DisplayName("Remove an object")
    void remove() {
        registry.register(trait);
        registry.remove(trait);

        assertNull(registry.get(trait.getId()));
    }

    @Test
    @DisplayName("Get all stored objects")
    void values() {
        registry.register(trait);
        registry.register(trait2);

        Collection<Trait> collection = registry.values();
        assertThat(collection, hasItems(trait, trait2));
    }
}