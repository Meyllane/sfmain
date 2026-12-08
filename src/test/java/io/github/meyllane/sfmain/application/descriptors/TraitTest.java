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
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class TraitTest {

    private Map<String, Object> input;

    @BeforeEach
    void setup() {
        input = new HashMap<>(Map.of(
                "ID", 1,
                "name", "TraitTest",
                "description", "DescriptionTest"
        ));
    }
    @Test
    @DisplayName("Return a valid Trait object when provided with the correct input Map")
    void correctMap() {
        Trait trait = Trait.fromMap(input);

        assertEquals(1, trait.getId());
        assertEquals("TraitTest", trait.getName());
        assertEquals("DescriptionTest", trait.getDescription());
    }

    @Test
    @DisplayName("Fails when ID is not castable in an int")
    void IDBadCast() {
        input.put("ID", "test");

        assertThrows(ClassCastException.class, () -> Trait.fromMap(input));
    }

    @DisplayName("Fails when a parameter is null")
    @ParameterizedTest(name = "When {0} is null")
    @MethodSource("nullMapProvider")
    void invalidMap(String key, String errorMessage) {
        input.put(key, null);

        Exception ex = assertThrows(NullPointerException.class, () -> Trait.fromMap(input));

        assertEquals(
                ex.getMessage(),
                errorMessage
        );
    }

    @DisplayName("Fails when a String parameter is empty")
    @ParameterizedTest(name = "Fails when {0} is empty")
    @MethodSource("emptyMapProvider")
    void failsWhenStringEmpty(String key, String errorMessage) {
        input.put(key, "");

        Exception ex = assertThrows(IllegalArgumentException.class, () -> Trait.fromMap(input));
        assertEquals(errorMessage, ex.getMessage());
    }

    static Stream<Arguments> nullMapProvider() {
        return Stream.of(
                Arguments.arguments("ID", ErrorMessage.get("trait.null_id")),
                Arguments.arguments("name", ErrorMessage.get("trait.null_name")),
                Arguments.arguments("description", ErrorMessage.get("trait.null_description"))
        );
    }

    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(
                Arguments.arguments("name", ErrorMessage.get("trait.empty_name")),
                Arguments.arguments("description", ErrorMessage.get("trait.empty_description"))
        );
    }
}