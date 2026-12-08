package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class QualityTest {

    Map<String, Object> input;

    @BeforeEach
    void setUp() {
        input = new HashMap<>(Map.of(
                "ID", 1,
                "name", "TestQuality",
                "value", 10,
                "hexColor", "#ffffff"
        ));
    }

    @Test
    @DisplayName("Creates a new Quality object when the inputs are correct")
    void correctInput() {
        Quality quality = Quality.fromMap(input);

        assertEquals(new Quality(1, "TestQuality", 10, "#ffffff"), quality);
    }

    @DisplayName("Fails when a parameter is null")
    @ParameterizedTest(name = "Fails when {0} is null")
    @MethodSource("nullMapProvider")
    void failsNullMap(String key, String errorMessage) {
        input.put(key, null);

        Exception ex = assertThrows(NullPointerException.class, () -> Quality.fromMap(input));
        assertEquals(errorMessage, ex.getMessage());
    }

    @DisplayName("Fails when the int cast is impossible")
    @ParameterizedTest(name = "Fails when {0} fails the int cast")
    @ValueSource(strings = {"ID", "value"})
    void failsBadCast(String key) {
        input.put(key, "test");

        assertThrows(ClassCastException.class, () -> Quality.fromMap(input));
    }

    @Test
    @DisplayName("Fails when name is empty")
    void failsNameEmpty() {
        input.put("name", "");

        Exception ex = assertThrows(IllegalArgumentException.class, () -> Quality.fromMap(input));
        assertEquals(ErrorMessage.get("quality.empty_name"), ex.getMessage());
    }

    @DisplayName("Fails when hexColor's format is incorrect")
    @ParameterizedTest(name = "Fails when hexColor is {0}")
    @ValueSource(strings = {"", "#", "ffffff", "#ffffff789"})
    void failsInvalidHexColor(String value) {
        input.put("hexColor", value);

        Exception ex = assertThrows(IllegalArgumentException.class, () -> Quality.fromMap(input));

        assertEquals(ErrorMessage.get("quality.invalid_hex_color_format"), ex.getMessage());
    }

    static Stream<Arguments> nullMapProvider() {
        return Stream.of(
                Arguments.arguments("ID", ErrorMessage.get("quality.null_id")),
                Arguments.arguments("name", ErrorMessage.get("quality.null_name")),
                Arguments.arguments("value", ErrorMessage.get("quality.null_value")),
                Arguments.arguments("hexColor", ErrorMessage.get("quality.null_hex_color"))
        );
    }
}