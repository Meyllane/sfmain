package io.github.meyllane.sfmain.application.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jorel.commandapi.MockCommandAPIPlugin;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockito.Mock;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static dev.jorel.commandapi.CommandAPITestUtilities.*;

class CustomItemCommandTest {

    ServerMock server;
    TestSFMain plugin;
    PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        player = new PlayerMock(server, "mockPlayer", UUID.randomUUID());
        server.addSimpleWorld("testWorld");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Disabled("Until MockBukkit implements a player.give() method")
    @Test
    @DisplayName("Correctly gives the requested CustomItem")
    void give() {
        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();
        player.addAttachment(plugin, "sfmain.custom_item.give", true);

        assertCommandSucceeds(player, "ci give mockPlayer item_1 Mauvaise 1");

        ItemStack[] contents = player.getInventory().getContents();

        assertThat(contents.length).isEqualTo(1);
    }

    @DisplayName("Fails command")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("errorCaseProvider")
    void failsCommand(ErrorCase errorCase) {
        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();

        if (!errorCase.permission.isEmpty()) {
            player.addAttachment(plugin, errorCase.permission, true);
        }

        assertThatThrownBy(() -> dispatchCommand(player, errorCase.command))
                .hasMessageContaining(errorCase.errorMessage);
    }

    static Stream<Arguments> errorCaseProvider() {
        return Stream.of(
                new ErrorCase("ci give mockPlayer item_1 Mauvaise -10", "sfmain.custom_item.give", ErrorMessage.get("give.amount_negative")),
                new ErrorCase("ci give mockPlayer item_1 Mauvaise 0", "sfmain.custom_item.give", ErrorMessage.get("give.amount_negative")),
                new ErrorCase("ci give mockPlayer item_199 Mauvaise 1", "sfmain.custom_item.give", ErrorMessage.get("custom_item.unknown")),
                new ErrorCase("ci give mockPlayer item_1 nonexistent 1", "sfmain.custom_item.give", ErrorMessage.get("quality.registry.unknown")),
                new ErrorCase("ci give nonexistent item_1 Mauvaise 1", "sfmain.custom_item.give", ErrorMessage.get("give.null_player")),
                new ErrorCase("ci give mockPlayer item_1 Mauvaise 1", "", "Incorrect argument")
        ).map(Arguments::arguments);
    }

    private record ErrorCase(
            String command,
            String permission,
            String errorMessage
    ) {
        @Override
        public @NonNull String toString() {
            return command + " => " + errorMessage;
        }
    }
}