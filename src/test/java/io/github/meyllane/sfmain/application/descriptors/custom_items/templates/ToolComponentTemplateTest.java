package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ToolComponentInstance;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ToolComponentTemplateTest {
    ServerMock server;
    SFMain plugin;
    GlobalRegistry globalRegistry = new GlobalRegistry();
    MasterySpecialization spe = new MasterySpecialization(1, "testSpe");
    Map<String, Object> input;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        Registry<MasterySpecialization> registry = new Registry<>("masterySpe");
        registry.register(spe);
        globalRegistry.register(MasterySpecialization.class, registry);

        input = new HashMap<>(Map.of(
                "baseDurability", 10,
                "durabilityPerQuality", 5,
                "masterySpecialization", 1
        ));
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Creates a ToolComponentTemplate when the inputs are correct")
    void correctInputs(){
        ToolComponentTemplate template = new ToolComponentTemplate(input, globalRegistry);

        assertEquals(10, template.getBaseDurability());
        assertEquals(5, template.getDurabilityPerQuality());
        assertEquals(spe, template.getMasterySpecialization());
    }

    @Test
    @DisplayName("Creates a default ToolComponentInstance")
    void createDefault() {
        ToolComponentTemplate template = new ToolComponentTemplate(input, globalRegistry);
        ToolComponentInstance instance = template.createDefault(new InstanceContext(new Quality(1, "Base", 10, "#ffffff")));

        assertEquals(60, instance.getMaxDurability());
        assertEquals(spe, instance.getMasterySpecialization());
    }

    @Test
    @DisplayName("Retrieves a ToolComponentInstance from an ItemStack")
    void read() {
        ToolComponentTemplate template = new ToolComponentTemplate(input, globalRegistry);

        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
        item.setData(DataComponentTypes.MAX_DAMAGE, 60);

        ToolComponentInstance instance = template.read(item);

        assertEquals(60, instance.getMaxDurability());
        assertEquals(spe, instance.getMasterySpecialization());
    }

    @DisplayName("Fails when a parameter is invalid")
    @ParameterizedTest(name = "Fails when {0} is {1}")
    @MethodSource("invalidMapProvider")
    void failsInvalid(String key, Object value, String errorMessage) {
        input.put(key, value);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> new ToolComponentTemplate(input, globalRegistry));

        assertEquals(errorMessage, exception.getMessage());
    }

    static Stream<Arguments> invalidMapProvider() {
        return Stream.of(
                Arguments.arguments("baseDurability", null, ErrorMessage.get("tool_comp_template.invalid_base_durability")),
                Arguments.arguments("baseDurability", -10, ErrorMessage.get("tool_comp_template.invalid_base_durability")),
                Arguments.arguments("baseDurability", 0, ErrorMessage.get("tool_comp_template.invalid_base_durability")),
                Arguments.arguments("baseDurability", "test", ErrorMessage.get("tool_comp_template.invalid_base_durability")),

                Arguments.arguments("durabilityPerQuality", null, ErrorMessage.get("tool_comp_template.invalid_durability_per_quality")),
                Arguments.arguments("durabilityPerQuality", -10, ErrorMessage.get("tool_comp_template.invalid_durability_per_quality")),
                Arguments.arguments("durabilityPerQuality", "test", ErrorMessage.get("tool_comp_template.invalid_durability_per_quality")),

                Arguments.arguments("masterySpecialization", null, ErrorMessage.get("tool_comp_template.invalid_mastery_spe_id")),
                Arguments.arguments("masterySpecialization", "test", ErrorMessage.get("tool_comp_template.invalid_mastery_spe_id")),
                Arguments.arguments("masterySpecialization", 999, ErrorMessage.get("tool_comp_template.unknown_mastery_spe_id"))
        );
    }
}