package io.github.meyllane.sfmain.application.descriptors.custom_items.instances;

import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.custom_items.NamespaceKeyManager;
import io.github.retrooper.packetevents.PacketEventsPlugin;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.plugin.PluginMock;

import static org.junit.jupiter.api.Assertions.*;

class ToolComponentInstanceTest {
    MasterySpecialization spe = new MasterySpecialization(1, "TestSpe");

    ServerMock server;
    SFMain plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Correctly writes to an ItemStack")
    void write() {
        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
        ToolComponentInstance instance = new ToolComponentInstance(60, spe);
        instance.write(item);

        assertTrue(item.hasData(DataComponentTypes.MAX_DAMAGE));
        assertEquals(60, item.getData(DataComponentTypes.MAX_DAMAGE));
    }
}