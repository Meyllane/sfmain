package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesTest {

    HashMap<String, Object> input;

    @BeforeEach
    void setup() {
        input = new HashMap<>(Map.of(
                "ID", 1,
                "name", "TestSpecies"
        ));
    }

    @Test
    @DisplayName("Returns a valid Species object when provided with correct input map")
    void validInput() {
        Species species = Species.fromMap(input);

        assertEquals(1, species.id());
        assertEquals("TestSpecies", species.name());
    }

    @Test
    @DisplayName("Fails when ID is not castable in an int")
    void IDBadCast() {
        input.put("ID", "test");

        assertThrows(ClassCastException.class, () -> Species.fromMap(input));
    }

    @Test
    @DisplayName("Fails when name is empty")
    void failsNameEmpty() {
        input.put("name", "");

        Exception ex = assertThrows(IllegalArgumentException.class, () -> Species.fromMap(input));
        assertEquals(ErrorMessage.get("species.empty_name"), ex.getMessage());
    }

    @DisplayName("Fails when a parameter is null")
    @ParameterizedTest(name = "Fails when {0} is null")
    @MethodSource("nullMapProvider")
    void nullInput(String key, String errorMessage) {
        input.put(key, null);

        Exception ex = assertThrows(NullPointerException.class, () -> Species.fromMap(input));
        assertEquals(errorMessage, ex.getMessage());
    }

    static Stream<Arguments> nullMapProvider() {
        return Stream.of(
                Arguments.arguments("ID", ErrorMessage.get("species.null_id")),
                Arguments.arguments("name", ErrorMessage.get("species.null_name"))
        );
    }
}