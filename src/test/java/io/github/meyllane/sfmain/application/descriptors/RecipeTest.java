package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.test_utils.Fixtures;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

class RecipeTest {

    Fixtures fixtures;
    GlobalRegistry globalRegistry;
    Map<String, Object> config;
    Recipe expected;

    @BeforeEach
    void setUp() throws InvalidConfigurationException {
        fixtures = new Fixtures();

        fixtures.createMastery();
        fixtures.createMasterySpecialization();

        fixtures.createCustomItemTemplate();
        fixtures.createCustomItemTemplate();

        globalRegistry = fixtures.createGlobalRegistry();

        config = new HashMap<>(Map.of(
                "ID", 1,
                "inputs", List.of(1, 1),
                "output", 2,
                "require_tool", false,
                "mastery", 1,
                "specialization", 1
        ));

        expected = new Recipe(
                List.of(fixtures.itemTemplates().getFirst(), fixtures.itemTemplates().getFirst()),
                fixtures.itemTemplates().get(1),
                fixtures.masteries().getFirst(),
                fixtures.masterySpecializations().getFirst(),
                false
        );
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    @DisplayName("Creates a Recipe with the correct inputs")
    void fromMap() {
        Recipe loaded = Recipe.fromMap(config, globalRegistry);

        assertThat(loaded)
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(expected);
    }

    @DisplayName("Creates a Recipe with other valid inputs")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("otherValidInputProvider")
    void otherValidInput(OtherValidInput input) {
        input.configModifier.accept(config);

        Recipe loaded = Recipe.fromMap(config, globalRegistry);

        input.recipeModifier.accept(expected);

        assertThat(loaded)
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(expected);
    }

    @DisplayName("Fails to create a Recipe")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("errorCaseProvider")
    void fails(ErrorCase errorCase) {
        errorCase.configModifier.accept(config);

        assertThatThrownBy(() -> Recipe.fromMap(config, globalRegistry))
                .hasMessage(errorCase.errorMessage);
    }

    static Stream<Arguments> errorCaseProvider() {
        return Stream.of(
                new ErrorCase("inputs is null", (c) -> c.put("inputs", null), ErrorMessage.get("recipe.null_inputs")),
                new ErrorCase("inputs is empty", (c) -> c.put("inputs", List.of()), ErrorMessage.get("recipe.empty_inputs")),
                new ErrorCase("inputs are unknown", (c) -> c.put("inputs", List.of(9990)), ErrorMessage.get("recipe.unknown_custom_item_template_inputs")),
                new ErrorCase("output is null", (c) -> c.put("output", null), ErrorMessage.get("recipe.null_output")),
                new ErrorCase("output is unknown", (c) -> c.put("output", 999), ErrorMessage.get("recipe.unknown_custom_item_template_output"))
        ).map(Arguments::arguments);
    }

    static Stream<Arguments> otherValidInputProvider() {
        return Stream.of(
                new OtherValidInput("requireTool is true", (config) -> config.put("requireTool", true), (rec) -> rec.setRequireTool(false)),
                new OtherValidInput("mastery is unset (-1)", (config) -> config.put("mastery", -1), (rec) -> rec.setMastery(null)),
                new OtherValidInput("specialization is unset (-1)", (config) -> config.put("specialization", -1), (rec) -> rec.setMasterySpecialization(null))
        ).map(Arguments::arguments);
    }

    private record OtherValidInput(
            String name,
            Consumer<Map<String, Object>> configModifier,
            Consumer<Recipe> recipeModifier
    ) {
        @Override
        public @NotNull String toString() {
            return name;
        }
    }

    private record ErrorCase(
            String name,
            Consumer<Map<String, Object>> configModifier,
            String errorMessage
    ) {
        @Override
        public String toString() {
            return name;
        }
    }
}