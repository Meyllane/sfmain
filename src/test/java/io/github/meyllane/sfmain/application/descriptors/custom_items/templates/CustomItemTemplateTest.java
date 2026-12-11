package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.NamespaceKeyManager;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.CustomItemInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ToolComponentInstance;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CustomItemTemplateTest {
    ServerMock server;
    SFMain plugin;
    Quality quality = new Quality(5, "Base", 10, "#ffffff");
    MasterySpecialization masterySpecialization = new MasterySpecialization(1, "MasterySpe");

    GlobalRegistry globalRegistry = new GlobalRegistry();
    Map<String, Object> baseInput;
    Map<String, Object> components;


    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        Registry<MasterySpecialization> speRegistry = new Registry<>("spe");
        speRegistry.register(masterySpecialization);
        globalRegistry.register(MasterySpecialization.class, speRegistry);

        baseInput = new HashMap<>(Map.of(
                "ID", 1,
                "short_name", "testItem",
                "full_name", "Test Item",
                "description", "Test description",
                "material", "DIAMOND_PICKAXE",
                "texture", "testTexture"
        ));

        components = new HashMap<>(Map.of(
                "tool", new HashMap<String, Object>(Map.of(
                        "baseDurability", 10,
                        "durabilityPerQuality", 5,
                        "masterySpecialization", 1
                ))
        ));
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Creates a CustomItemTemplate when provided with correct inputs and no Components")
    void correctBaseInput() {
        CustomItemTemplate template = CustomItemTemplate.fromMap(baseInput, globalRegistry);

        assertEquals(1, template.getId());
        assertEquals("testItem", template.getShortName());
        assertEquals("Test Item", template.getFullName());
        assertEquals("Test description", template.getDescription());
        assertEquals(Material.DIAMOND_PICKAXE, template.getMaterial());
        assertEquals("testTexture", template.getTexture());
    }

    @Test
    @DisplayName("Creates a CustomItemTemplate when provided with correct inputs AND Components")
    void correctComponents() {
        baseInput.put("components", components);

        CustomItemTemplate template = CustomItemTemplate.fromMap(baseInput, globalRegistry);
        ToolComponentTemplate toolTemplate = (ToolComponentTemplate) template.getComponents().getFirst();

        assertInstanceOf(ToolComponentTemplate.class, template.getComponents().getFirst());
        assertEquals(10, toolTemplate.getBaseDurability());
        assertEquals(5, toolTemplate.getDurabilityPerQuality());
        assertEquals(masterySpecialization, toolTemplate.getMasterySpecialization());
    }

    @Test
    @DisplayName("Get the TemplateCandidate from an ItemStack")
    void templateCandidate() {
        ItemStack itemStack = new ItemStack(Material.STICK);
        itemStack.editPersistentDataContainer(pdc -> {
           pdc.set(NamespaceKeyManager.id(), PersistentDataType.INTEGER, 1);
           pdc.set(NamespaceKeyManager.quality(), PersistentDataType.INTEGER, quality.id());
        });

        CustomItemTemplate.TemplateCandidate candidate = CustomItemTemplate.fromItemStack(itemStack);

        assertEquals(1, candidate.id());
        assertEquals(5, candidate.qualityId());
    }

    @Test
    @DisplayName("Reads from an ItemStack")
    void read() {
        baseInput.put("components", components);
        CustomItemTemplate template = CustomItemTemplate.fromMap(baseInput, globalRegistry);

        CustomItemInstance instance = template.createDefault(new InstanceContext(quality));
        ItemStack item = instance.getItemStack();

        CustomItemInstance read = template.read(item, quality);

        assertEquals(quality, read.getQuality());
        assertEquals(item, read.getItemStack());
    }

    @Test
    @DisplayName("Creates a default ItemStack")
    void createDefault() {
        baseInput.put("components", components);
        CustomItemTemplate template = CustomItemTemplate.fromMap(baseInput, globalRegistry);

        CustomItemInstance instance = template.createDefault(new InstanceContext(quality));
        ItemStack item = instance.getItemStack();

        List<Component> lore = item.lore();

        assertEquals(1, item.getPersistentDataContainer().get(NamespaceKeyManager.id(), PersistentDataType.INTEGER));
        assertEquals(5, item.getPersistentDataContainer().get(NamespaceKeyManager.quality(), PersistentDataType.INTEGER));
        assertEquals(60, item.getData(DataComponentTypes.MAX_DAMAGE));
        assertEquals(
                "[Test Item]",
                PlainTextComponentSerializer.plainText().serialize(item.displayName())
        );
        assertEquals("Test description", PlainTextComponentSerializer.plainText().serialize(lore.get(0)));
        assertEquals("ID: 1", PlainTextComponentSerializer.plainText().serialize(lore.get(1)));
        assertEquals("Qualité: Base", PlainTextComponentSerializer.plainText().serialize(lore.get(2)));
    }

    @DisplayName("Fails when the base inputs are invalid")
    @ParameterizedTest(name = "Fails when {0} is {1}")
    @MethodSource("invalidBaseInputProvider")
    void invalidBaseInput(String key, Object value, String errorMessage, Class<? extends Exception> expectedErrorClass) {
        baseInput.put(key, value);

        Exception exception = assertThrows(expectedErrorClass, () -> CustomItemTemplate.fromMap(baseInput, globalRegistry));

        assertEquals(errorMessage, exception.getMessage());
    }

    static Stream<Arguments> invalidBaseInputProvider() {
        return Stream.of(
                Arguments.arguments("ID", null, ErrorMessage.get("custom_item_template.null_id"), NullPointerException.class),
                Arguments.arguments("short_name", null, ErrorMessage.get("custom_item_template.null_short_name"), NullPointerException.class),
                Arguments.arguments("short_name", "", ErrorMessage.get("custom_item_template.empty_short_name"), IllegalArgumentException.class),
                Arguments.arguments("full_name", null, ErrorMessage.get("custom_item_template.null_full_name"), NullPointerException.class),
                Arguments.arguments("full_name", "", ErrorMessage.get("custom_item_template.empty_full_name"), IllegalArgumentException.class),
                Arguments.arguments("description", null, ErrorMessage.get("custom_item_template.null_description"), NullPointerException.class),
                Arguments.arguments("description", "", ErrorMessage.get("custom_item_template.empty_description"), IllegalArgumentException.class),
                Arguments.arguments("material", null, ErrorMessage.get("custom_item_template.null_material"), NullPointerException.class),
                Arguments.arguments("material", "", ErrorMessage.get("custom_item_template.empty_material"), IllegalArgumentException.class),
                Arguments.arguments("material", "AAAAA", ErrorMessage.get("custom_item_template.unknown_material"), NullPointerException.class),
                Arguments.arguments("texture", null, ErrorMessage.get("custom_item_template.null_texture"), NullPointerException.class)
        );
    }
}