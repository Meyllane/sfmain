package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MasteryTest {
    Map<String, Object> input;

    MasterySpecialization spe1 = new MasterySpecialization(1, "Spe1");
    MasterySpecialization spe2 = new MasterySpecialization(2, "Spe2");
    Registry<MasterySpecialization> speRegistry = new Registry<>("mastery_spe");
    GlobalRegistry globalRegistry = new GlobalRegistry();

    @BeforeEach
    void setUp() {
        speRegistry.register(spe1);
        speRegistry.register(spe2);

        globalRegistry.register(MasterySpecialization.class, speRegistry);

        input = new HashMap<>(Map.of(
                "ID", 1,
                "name", "TestMastery",
                "spe", List.of(1, 2)
        ));
    }

    @Test
    @DisplayName("Creates a new Mastery when the inputs are correct")
    void correctInputs() {
        Mastery mastery = Mastery.fromMap(input, globalRegistry);

        assertAll(
                () -> assertEquals(1, mastery.getId()),
                () -> assertEquals("TestMastery", mastery.getName()),
                () -> assertEquals(Set.of(spe1, spe2), mastery.getSpecializations())
        );
    }

    @Test
    @DisplayName("Fails when name is empty")
    void failsEmptyName() {
        input.put("name", "");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> Mastery.fromMap(input, globalRegistry));

        assertEquals(ErrorMessage.get("mastery.empty_name"), exception.getMessage());
    }

    @Test
    @DisplayName("Fails when spe is empty")
    void failsEmptySpe() {
        input.put("spe", List.of());

        Exception exception = assertThrows(IllegalArgumentException.class, () -> Mastery.fromMap(input, globalRegistry));

        assertEquals(ErrorMessage.get("mastery.empty_spe"), exception.getMessage());
    }

    @Test
    @DisplayName("Fails when the MasterySpecialization is not found")
    void failsUnknownMasterySpeID() {
        input.put("spe", List.of(999));

        Exception exception = assertThrows(IllegalArgumentException.class, () -> Mastery.fromMap(input, globalRegistry));

        assertEquals(ErrorMessage.get("mastery.unknown_spe_id"), exception.getMessage());
    }

    @DisplayName("Fails when a parameter is null")
    @ParameterizedTest(name = "Fails when {0} is null")
    @MethodSource("nullMapProvider")
    void failsNullMap(String key, String errorMessage) {
        input.put(key, null);

        Exception exception = assertThrows(NullPointerException.class, () -> Mastery.fromMap(input, globalRegistry));

        assertEquals(errorMessage, exception.getMessage());
    }

    static Stream<Arguments> nullMapProvider() {
        return Stream.of(
                Arguments.arguments("ID", ErrorMessage.get("mastery.null_id")),
                Arguments.arguments("name", ErrorMessage.get("mastery.null_name")),
                Arguments.arguments("spe", ErrorMessage.get("mastery.null_spe"))
        );
    }
}