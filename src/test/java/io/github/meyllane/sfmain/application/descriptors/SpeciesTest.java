package io.github.meyllane.sfmain.application.descriptors;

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

    @DisplayName("Fails when a parameter is null")
    @ParameterizedTest(name = "Fails when {0} is null")
    @MethodSource("nullMapProvider")
    void nullInput(String key, Object value) {
        input.put(key, value);

        assertThrows(NullPointerException.class, () -> Species.fromMap(input));
    }

    static Stream<Arguments> nullMapProvider() {
        return Stream.of(
                Arguments.arguments("ID", null),
                Arguments.arguments("name", null)
        );
    }
}