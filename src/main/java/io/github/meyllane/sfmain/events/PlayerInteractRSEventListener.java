package io.github.meyllane.sfmain.events;

import dev.jorel.commandapi.exceptions.WrapperCommandSyntaxException;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.CustomItemInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ToolComponentInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ProfileRSInteraction;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import io.github.meyllane.sfmain.utils.PluginMessageHandler;
import io.github.meyllane.sfmain.utils.PluginMessageType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class PlayerInteractRSEventListener implements Listener {
    private static final long RESET_TIME = 168; //Time, in hours, before reseting the number of interaction; 7 * 24h
    private final GlobalRegistry globalRegistry;
    private final Repository<ProfileEntity, Profile> repo;
    private final SFMain plugin;

    public PlayerInteractRSEventListener(GlobalRegistry globalRegistry, Repository<ProfileEntity, Profile> repo, SFMain plugin) {
        this.globalRegistry = globalRegistry;
        this.repo = repo;
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteractRSEvent(PlayerInteractEvent event) throws WrapperCommandSyntaxException {
        if (event.getAction().isLeftClick()) return;

        if (event.getHand() == EquipmentSlot.OFF_HAND) return;

        Block block = event.getClickedBlock();
        if (block == null) return;
        ResourceSpot spot = globalRegistry.get(ResourceSpot.class).get(ResourceSpot.BY_LOCATION, block.getLocation());
        if (spot == null) return;

        try {
            if (!spot.isSetup()) throw new SFException(ErrorMessage.get("resource_spot.not_setup"));

            Player player = event.getPlayer();
            Profile profile = getActiveProfile(player);
            ProfileRSInteraction prs = getOrCreatePRS(profile, spot);

            checkInteractionLimit(prs, spot);

            CustomItemInstance instanceInHand = getCustomItemInstanceInHand(player);
            int score = spot.getInteractionScore(instanceInHand, profile);

            Quality quality = scoreToQuality(score);

            CustomItemInstance lootInstance = spot.getItemTemplate().createDefault(new InstanceContext(quality));
            lootInstance.getItemStack().setAmount(1);

            giveItemToPlayer(player, lootInstance.getItemStack());

            if (instanceInHand != null && instanceInHand.getComponents().stream().anyMatch(c -> c instanceof ToolComponentInstance))
                instanceInHand.getItemStack().setData(DataComponentTypes.DAMAGE, 1);

            updatePRS(prs, profile);

        } catch (Exception e) {
            PluginMessageHandler.handleErrors(event.getPlayer(), e);
        }
    }

    private Profile getActiveProfile(Player player) throws SFException {
        Profile profile = globalRegistry.get(User.class).get(User.BY_MINECRAFT_UUID, player.getUniqueId().toString()).getActiveProfile();
        if (profile == null) throw new SFException(ErrorMessage.get("resource_spot.no_profile"));

        return profile;
    }

    private ProfileRSInteraction getOrCreatePRS(Profile profile, ResourceSpot spot) {
        Optional<ProfileRSInteraction> prs = profile.getProfileRSInteractions().stream()
                .filter(p -> Objects.equals(p.getResourceSpot().getId(), spot.getId()))
                .findFirst();

        if (prs.isPresent()) return prs.get();

        ProfileRSInteraction newPRS = new ProfileRSInteraction(spot, 0, LocalDateTime.now());

        profile.addProfileRSInteraction(newPRS);

        return newPRS;
    }

    private void checkInteractionLimit(ProfileRSInteraction prs, ResourceSpot spot) throws SFException {
        Duration duration = Duration.between(prs.getLastInteractionDate(), LocalDateTime.now());

        if (prs.getNbInteraction() == spot.getMaxInteraction() && duration.toHours() < RESET_TIME) {
            Duration remaining = Duration.ofHours(RESET_TIME).minus(duration);
            String formattedRemaining = String.format("%02d:%02d:%02d",
                    remaining.toHours(),
                    remaining.toMinutesPart(),
                    remaining.toSecondsPart()
            );
            throw new SFException(String.format(ErrorMessage.get("resource_spot.max_interaction"), formattedRemaining));
        } else if (duration.toHours() >= RESET_TIME) {
            prs.setNbInteraction(0);
        }
    }

    private void updatePRS(ProfileRSInteraction prs, Profile profile) {
        prs.increaseInteractionCount();
        prs.setLastInteractionDate(LocalDateTime.now());
        Bukkit.getScheduler().runTaskAsynchronously(
                this.plugin,
                () -> repo.update(profile)
        );
    }

    private CustomItemInstance getCustomItemInstanceInHand(Player player) {
        CustomItemInstance instance = getInstanceFromItem(player.getInventory().getItemInMainHand());
        if (instance == null) instance = getInstanceFromItem(player.getInventory().getItemInOffHand());

        return instance;
    }

    private CustomItemInstance getInstanceFromItem(ItemStack heldItem) {
        CustomItemTemplate.TemplateCandidate candidate = CustomItemTemplate.fromItemStack(heldItem);
        if (candidate.id() == null || candidate.qualityId() == null) return null;

        CustomItemTemplate template = globalRegistry.get(CustomItemTemplate.class)
                .get(candidate.id());

        if (template == null) return null;

        Quality quality = globalRegistry.get(Quality.class).get(candidate.qualityId());

        if (quality == null) return null;

        return template.read(heldItem, quality);
    }

    private Quality scoreToQuality(int score) {
        if (score <= -1) return globalRegistry.get(Quality.class).get(0);
        if (score <= 2)  return globalRegistry.get(Quality.class).get(1);
        if (score <= 5)  return globalRegistry.get(Quality.class).get(2);

        return globalRegistry.get(Quality.class).get(3);
    }

    private void giveItemToPlayer(Player player, ItemStack item) throws SFException {
        Map<Integer, ItemStack> remaining = player.getInventory().addItem(item);
        if (!remaining.isEmpty()) throw new SFException(ErrorMessage.get("resource_spot.full_inventory"));
    }
}