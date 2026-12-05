package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GlobalRegistryTest {

    private GlobalRegistry globalRegistry;
    private final Registry<Trait> registry = new Registry<>("trait");

    @BeforeEach
    void setup() {
        globalRegistry = new GlobalRegistry();
    }

    @Test
    @DisplayName("Register and getting a new Registry")
    void register() {
        globalRegistry.register(Trait.class, registry);

        assertEquals(globalRegistry.get(Trait.class), registry);
    }

    @Test
    @DisplayName("Fail when the key already exists")
    void failDuplicateRegistry() {
        globalRegistry.register(Trait.class, registry);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> globalRegistry.register(Trait.class, registry));
        assertEquals(
                ex.getMessage(),
                String.format(
                        ErrorMessage.get("global_registry.duplicate_registry_key"),
                        Trait.class.getSimpleName()
                )
        );
    }


    @Test
    @DisplayName("Fail when the requested registry is null")
    void failGettingNullRegistry() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> globalRegistry.get(Trait.class));

        assertEquals(
                ex.getMessage(),
                String.format(
                        ErrorMessage.get("global_registry.null_registry"),
                        Trait.class.getSimpleName()
                )
        );
    }
}