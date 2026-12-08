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

class MasterySpecializationTest {
    Map<String, Object> input;

    @BeforeEach
    void setUp() {
        input = new HashMap<>(Map.of(
                "ID", 1,
                "name", "TestMasterySpe"
        ));
    }

    @Test
    @DisplayName("Creates a new MasterySpecialization when the inputs are correct")
    void correctInputs() {
        MasterySpecialization correct = new MasterySpecialization(1, "TestMasterySpe");

        MasterySpecialization candidate = MasterySpecialization.fromMap(input);

        assertEquals(correct, candidate);
    }

    @Test
    @DisplayName("Fails if ID is not castable to int")
    void failsIntBadCast() {
        input.put("ID", "test");

        assertThrows(ClassCastException.class, () -> MasterySpecialization.fromMap(input));
    }

    @Test
    @DisplayName("Fails if name is empty")
    void failsEmptyName() {
        input.put("name", "");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> MasterySpecialization.fromMap(input));

        assertEquals(ErrorMessage.get("mastery_spe.empty_name"), exception.getMessage());
    }

    @DisplayName("Fails when a parameter is null")
    @ParameterizedTest(name = "Fails when {0} is null")
    @MethodSource("nullMapProvider")
    void failsNullMap(String key, String errorMessage) {
        input.put(key, null);

        Exception exception = assertThrows(NullPointerException.class, () -> MasterySpecialization.fromMap(input));

        assertEquals(errorMessage, exception.getMessage());
    }

    static Stream<Arguments> nullMapProvider() {
        return Stream.of(
                Arguments.arguments("ID", ErrorMessage.get("mastery_spe.null_id")),
                Arguments.arguments("name", ErrorMessage.get("mastery_spe.null_name"))
        );
    }
}