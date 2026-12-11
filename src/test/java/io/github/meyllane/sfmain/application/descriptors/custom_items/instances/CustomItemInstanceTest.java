package io.github.meyllane.sfmain.application.descriptors.custom_items.instances;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.NamespaceKeyManager;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.ToolComponentTemplate;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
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
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CustomItemInstanceTest {
    ServerMock server;
    SFMain plugin;

    Quality quality = new Quality(5, "Base", 1, "#ffffff");
    MasterySpecialization masterySpecialization = new MasterySpecialization(1, "MasterySpe");

    CustomItemTemplate template = new CustomItemTemplate(
            1,
            "shortName",
            "Full Name",
            "Description",
            Material.DIAMOND_PICKAXE,
            "texture"
    );

    GlobalRegistry globalRegistry = new GlobalRegistry();
    ToolComponentTemplate toolTemplate;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        Registry<MasterySpecialization> masterySpecializationRegistry = new Registry<>("masterySpe");
        masterySpecializationRegistry.register(masterySpecialization);
        globalRegistry.register(MasterySpecialization.class, masterySpecializationRegistry);

        toolTemplate = new ToolComponentTemplate(Map.of(
                "baseDurability", 10,
                "durabilityPerQuality", 5,
                "masterySpecialization", 1
        ), globalRegistry);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Writes correctly to an ItemStack")
    void write() {
        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);

        CustomItemInstance instance = new CustomItemInstance(template, quality, item);
        instance.addComponent(toolTemplate.createDefault(new InstanceContext(quality)));
        instance.write();

        List<Component> lore = item.lore();

        assertEquals(1, item.getPersistentDataContainer().get(NamespaceKeyManager.id(), PersistentDataType.INTEGER));
        assertEquals(5, item.getPersistentDataContainer().get(NamespaceKeyManager.quality(), PersistentDataType.INTEGER));
        assertEquals(15, item.getData(DataComponentTypes.MAX_DAMAGE));
        assertEquals(
                "[Full Name]",
                PlainTextComponentSerializer.plainText().serialize(item.displayName())
        );
        assertEquals("Description", PlainTextComponentSerializer.plainText().serialize(lore.get(0)));
        assertEquals("ID: 1", PlainTextComponentSerializer.plainText().serialize(lore.get(1)));
        assertEquals("Qualité: Base", PlainTextComponentSerializer.plainText().serialize(lore.get(2)));
    }
}