package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class IndexTest {
    private Index<String, Trait> index;
    private final Trait trait = new Trait(1, "testName", "testDesc");

    @BeforeEach
    void setup() {
        index = new Index<>(Trait::getName);
    }

    @DisplayName("Register and get an object")
    @Test
    void register() {
        index.register(trait);

        assertEquals(trait, index.get("testName"));
    }

    @Test
    @DisplayName("Remove an object")
    void remove() {
        index.register(trait);
        index.remove(trait);

        assertNull(index.get("testName"));
    }

    @Test
    @DisplayName("Fail when the key is already in the index")
    void failOnDuplicate() {
        index.register(trait);

        Exception exception =  assertThrows(IllegalArgumentException.class, () -> index.register(trait));
        assertEquals(exception.getMessage(), String.format(ErrorMessage.get("index.duplicate_key"), trait.getName()));
    }
}