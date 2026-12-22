package io.github.meyllane.sfmain.application.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.zaxxer.hikari.HikariDataSource;
import dev.jorel.commandapi.MockCommandAPIPlugin;
import dev.jorel.commandapi.exceptions.WrapperCommandSyntaxException;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.TestSFMain;
import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.mappers.ResourceSpotMapper;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.hibernate.SessionFactory;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static dev.jorel.commandapi.CommandAPITestUtilities.*;
import static org.assertj.core.api.Assertions.*;

class ResourceSpotCommandTest {
    SessionFactory sessionFactory;
    ServerMock server;
    static TestSFMain plugin;
    PlayerMock player;
    World world;
    ResourceSpotMapper mapper;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockCommandAPIPlugin.load();
        plugin = MockBukkit.load(TestSFMain.class);

        sessionFactory = plugin.getSessionFactory();

        world = server.addSimpleWorld("testWorld");
        player = new PlayerMock(server, "mockPlayer", UUID.randomUUID());
        mapper = new ResourceSpotMapper(
                plugin.getGlobalRegistry(),
                server
        );
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Disabled("Waiting for an implementation of getTargetBlockExact")
    @Test
    @DisplayName("Creates a new ResourceSpot")
    void create() {
        player.addAttachment(plugin, "sfmain.resource_spot.create", true);

        player.teleport(new Location(world, 0, -60, 0, 180, 90));

        assertCommandSucceeds(player, "rs create newSpot");
        server.getScheduler().waitAsyncTasksFinished();

        //Finish test once the needed method is implemented
    }

    @DisplayName("Updates a ResourceSpot")
    @ParameterizedTest(name = "When {0} is updated")
    @MethodSource("validUpdateCaseProvider")
    void update(UpdateCase updateCase) {
        ResourceSpot spot = getResourceSpot();

        server.addPlayer(player);
        server.getScheduler().waitAsyncTasksFinished();
        player.setOp(true);
        String command = "rs update " + updateCase.subcommand + " baseSpot " + updateCase.value;

        assertCommandSucceedsWithArguments(player, command, updateCase.args.toArray(Object[]::new));

        server.getScheduler().waitAsyncTasksFinished();

        updateCase.consumer.accept(spot);

        ResourceSpot fromDB = sessionFactory.fromTransaction(session -> {
            ResourceSpotEntity entity = session.find(ResourceSpotEntity.class, 1);
            return mapper.toModel(entity);
        });

        assertThat(fromDB)
                .usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(spot);
    }

    @Test
    @DisplayName("Deletes a ResourceSpot")
    void delete() {
        ResourceSpot spot = getResourceSpot();

        server.addPlayer(player);
        player.setOp(true);
        server.getScheduler().waitAsyncTasksFinished();

        assertCommandSucceeds(player, "rs delete baseSpot");
        server.getScheduler().waitAsyncTasksFinished();

        ResourceSpotEntity entity = sessionFactory.fromTransaction(session -> session.find(ResourceSpotEntity.class, 1));

        assertThat(entity).isNull();
        assertThat(plugin.getGlobalRegistry().get(ResourceSpot.class).get(1)).isNull();
    }

    @Test
    @DisplayName("Fails to delete a non-existent ResourceSpot")
    void failDeleteUnknown() {
        server.addPlayer(player);
        player.setOp(true);
        server.getScheduler().waitAsyncTasksFinished();

        Exception exception = assertThrows(CommandSyntaxException.class, () -> dispatchCommand(player, "rs delete baseSpot"));

        assertThat(exception.getMessage()).contains(ErrorMessage.get("resource_spot.unknown_name"));
    }

    @DisplayName("Fails to update when the player does not have the permission")
    @ParameterizedTest(name = "When {0} is updated")
    @MethodSource("validUpdateCaseProvider")
    void failsUpdateNoPerm(UpdateCase updateCase) {
        String command = "rs update " + updateCase.subcommand + " baseSpot " + updateCase.value;

        Exception exception = assertThrows(CommandSyntaxException.class, () -> dispatchCommand(player, command));

        assertThat(exception.getMessage())
                .contains("Incorrect argument");
    }

    @DisplayName("Fails to update because of invalid parameters")
    @ParameterizedTest(name = "When {0}")
    @MethodSource("updateErrorCaseProvider")
    void failsUpdateErrorCase(ErrorCase errorCase) {
        ResourceSpot spot = getResourceSpot();

        server.addPlayer(player);
        player.setOp(true);

        String command = "rs update " + errorCase.subcommand + " baseSpot " + errorCase.value;

        Exception exception = assertThrows(CommandSyntaxException.class, () -> dispatchCommand(player, command));

        assertThat(exception.getMessage()).contains(errorCase.errorMessage);
    }

    static Stream<Arguments> validUpdateCaseProvider() {
        return Stream.of(
                new UpdateCase(
                        "name", "newName", List.of("baseSpot", "newName"),
                        (rs) -> assertThat(rs.getName()).isEqualTo("newName")
                ),
                new UpdateCase(
                        "item", "item_2", List.of("baseSpot", "item_2"),
                        (rs) -> {
                            CustomItemTemplate expected = plugin.getGlobalRegistry().get(CustomItemTemplate.class).get(2);
                            assertThat(rs.getItemTemplate())
                                    .usingRecursiveComparison()
                                    .withStrictTypeChecking()
                                    .isEqualTo(expected);
                }),
                new UpdateCase(
                        "max_interaction", "55", List.of("baseSpot", 55),
                        (rs) -> assertThat(rs.getMaxInteraction()).isEqualTo(55)
                ),
                new UpdateCase(
                        "quality", "Commune", List.of("baseSpot", "Commune"),
                        (rs) -> {
                            Quality expected = plugin.getGlobalRegistry().get(Quality.class).get(2);
                            assertThat(rs.getQuality())
                                    .usingRecursiveComparison()
                                    .withStrictTypeChecking()
                                    .isEqualTo(expected);
                }),
                new UpdateCase(
                        "mastery_specialization", "Soudeur", List.of("baseSpot", "Soudeur"),
                        (rs) -> {
                            MasterySpecialization expected = plugin.getGlobalRegistry().get(MasterySpecialization.class).get(2);
                            assertThat(rs.getMasterySpecialization())
                                    .usingRecursiveComparison()
                                    .withStrictTypeChecking()
                                    .isEqualTo(expected);
                })
        ).map(Arguments::arguments);
    }

    static Stream<Arguments> updateErrorCaseProvider() {
        return Stream.of(
                new ErrorCase("name", "", "Incorrect argument"),
                new ErrorCase("name", "baseSpot", ErrorMessage.get("resource_spot.duplicate_name")),
                new ErrorCase("item", "item_999", ErrorMessage.get("custom_item_template.registry.unknown_short_name")),
                new ErrorCase("max_interaction", "test", "Expected integer"),
                new ErrorCase("max_interaction", "-1", ErrorMessage.get("resource_spot.invalid_max_interaction")),
                new ErrorCase("max_interaction", "0", ErrorMessage.get("resource_spot.invalid_max_interaction")),
                new ErrorCase("quality", "nonexistent", ErrorMessage.get("quality.registry.unknown")),
                new ErrorCase("mastery_specialization", "nonexistent", ErrorMessage.get("mastery_spe.registry.unknown"))
        ).map(Arguments::arguments);
    }

    private ResourceSpot getResourceSpot() {
        ResourceSpot spot = sessionFactory.fromTransaction(session -> {
            ResourceSpotEntity entity = new ResourceSpotEntity();
            entity.setName("baseSpot");
            entity.setMaxInteraction(2);
            entity.setQualityId(1);
            entity.setMasterySpecializationId(1);
            entity.setCustomItemTemplateId(1);
            entity.setLocation(new Location(world, 0, 0, 0));

            session.persist(entity);
            session.flush();

            return mapper.toModel(entity);
        });

        plugin.getGlobalRegistry().get(ResourceSpot.class).register(spot);
        return spot;
    }

    private record UpdateCase(
            String subcommand,
            String value,
            List<Object> args,
            Consumer<ResourceSpot> consumer
    ) {
        @Override
        public @NonNull String toString() {
            return subcommand;
        }
    }

    private record ErrorCase(
            String subcommand,
            String value,
            String errorMessage
    ) {
        @Override
        public @NonNull String toString() {
            return subcommand + " = " + value;
        }
    }

}