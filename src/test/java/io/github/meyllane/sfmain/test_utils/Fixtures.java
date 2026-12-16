package io.github.meyllane.sfmain.test_utils;

import io.github.meyllane.sfmain.application.descriptors.*;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.ArrayList;
import java.util.List;

public class Fixtures {
    private final List<Trait> traits = new ArrayList<>();
    private final List<Species> species = new ArrayList<>();
    private final List<Mastery> masteries = new ArrayList<>();
    private final List<MasterySpecialization> masterySpecializations = new ArrayList<>();
    private final List<Quality> qualities = new ArrayList<>();
    private final List<CustomItemTemplate> itemTemplates = new ArrayList<>();
    private final List<ResourceSpot> resourceSpots = new ArrayList<>();
    private final List<Profile> profiles = new ArrayList<>();

    public Trait createTrait() {
        int id = traits.size() + 1;
        Trait trait = new Trait(id, "TestTrait" + id, "Test Description " + id);
        traits.add(trait);

        return trait;
    }

    public Species createSpecies() {
        int id = species.size() + 1;
        Species sp = new Species(id, "TestSpecies" + id);
        species.add(sp);

        return sp;
    }

    public Mastery createMastery() {
        int id = masteries.size() + 1;
        Mastery mastery = new Mastery(id, "TestMastery" + id);
        masteries.add(mastery);

        return mastery;
    }

    public MasterySpecialization createMasterySpecialization() {
        int id = masterySpecializations.size() + 1;
        MasterySpecialization masterySpecialization = new MasterySpecialization(id, "TestMasterySpecialization" + id);
        masterySpecializations.add(masterySpecialization);

        return masterySpecialization;
    }

    public Quality createQuality() {
        int id = qualities.size() + 1;
        Quality quality = new Quality(id, "TestQuality" +id, 1, "#ffffff");
        qualities.add(quality);

        return quality;
    }

    public CustomItemTemplate createCustomItemTemplate() {
        int id = itemTemplates.size() + 1;
        CustomItemTemplate template = new CustomItemTemplate(
                id,
                "shortName " + id,
                "Full Name " + id,
                "Description " + id,
                Material.DIAMOND_PICKAXE,
                "texture"
        );

        itemTemplates.add(template);

        return template;
    }

    public ResourceSpot createResourceSpot(Location loc, CustomItemTemplate template, Quality quality, MasterySpecialization spe) {
        int id = resourceSpots.size() + 1;

        ResourceSpot spot = new ResourceSpot(
                id,
                "ResourceSpot " + id,
                loc,
                template,
                20,
                quality,
                spe
        );

        resourceSpots.add(spot);

        return spot;
    }

    public Profile createProfile(Species specie) {
        int id = profiles.size() + 1;
        Profile profile = new Profile(
                id,
                "Profile " + id,
                100 + id,
                "Profile description " + id,
                specie
        );
        profiles.add(profile);

        return profile;
    }

    public GlobalRegistry createGlobalRegistry() {
        GlobalRegistry registry = new GlobalRegistry();

        registry.register(Trait.class, createRegistry("traits", traits));
        registry.register(Species.class, createRegistry("species", species));
        registry.register(Mastery.class, createRegistry("masteries", masteries));
        registry.register(MasterySpecialization.class, createRegistry("masterySpe", masterySpecializations));
        registry.register(Quality.class, createRegistry("qualities", qualities));
        registry.register(CustomItemTemplate.class, createRegistry("itemTemplates", itemTemplates));
        registry.register(ResourceSpot.class, createRegistry("resourceSpot", resourceSpots));
        registry.register(Profile.class, createRegistry("profiles", profiles));

        return registry;
    }

    private <T extends Identifiable> Registry<T> createRegistry(String label, List<T> elems) {
        Registry<T> registry = new Registry<>(label);
        elems.forEach(registry::register);

        return registry;
    }

    public List<Trait> traits() {
        return traits;
    }

    public List<Species> species() {
        return species;
    }

    public List<Mastery> masteries() {
        return masteries;
    }

    public List<MasterySpecialization> masterySpecializations() {
        return masterySpecializations;
    }

    public List<Quality> qualities() {
        return qualities;
    }

    public List<ResourceSpot> resourceSpots() { return resourceSpots;}

    public List<CustomItemTemplate> itemTemplates() { return itemTemplates;}

    public List<Profile> profiles() { return profiles;}

    public YamlConfiguration getDatabaseYamlConfiguration() throws InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString("""
                url: jdbc:h2:mem:test;MODE=MySQL
                user: "root"
                password: ""
                """);
        return config;
    }
}
