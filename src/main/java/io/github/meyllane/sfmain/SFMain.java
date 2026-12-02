package io.github.meyllane.sfmain;

import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.application.descriptors.*;
import io.github.meyllane.sfmain.application.descriptors.custom_items.ItemComponentTemplateFactory;
import io.github.meyllane.sfmain.application.descriptors.custom_items.NamespaceKeyManager;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ItemComponentInstance;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.ItemComponentTemplate;
import io.github.meyllane.sfmain.application.loaders.DatabaseLoader;
import io.github.meyllane.sfmain.application.loaders.support.LoaderSupport;
import io.github.meyllane.sfmain.application.managers.ResourceSpotHighlightManager;
import io.github.meyllane.sfmain.application.mappers.ProfileMapper;
import io.github.meyllane.sfmain.application.mappers.ResourceSpotMapper;
import io.github.meyllane.sfmain.application.mappers.UserMapper;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.application.models.ResourceSpot;
import io.github.meyllane.sfmain.application.models.User;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Index;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.commands.ProfileCommand;
import io.github.meyllane.sfmain.commands.custom_item.CustomItemCommand;
import io.github.meyllane.sfmain.commands.resource_spot.ResourceSpotCommand;
import io.github.meyllane.sfmain.commands.user.UserCommand;
import io.github.meyllane.sfmain.events.PlayerInteractRSEventListener;
import io.github.meyllane.sfmain.events.PlayerJoinEventListener;
import io.github.meyllane.sfmain.persistence.database.FlywayMigrator;
import io.github.meyllane.sfmain.persistence.database.HibernateUtil;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import io.github.meyllane.sfmain.persistence.database.entities.ResourceSpotEntity;
import io.github.meyllane.sfmain.persistence.database.entities.UserEntity;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.hibernate.SessionFactory;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class SFMain extends JavaPlugin {
    private final HashMap<Class<?>, YamlConfiguration> yamlMap = new HashMap<>();
    private final GlobalRegistry globalRegistry = new GlobalRegistry();
    private final HashMap<Class<?>, Repository<?, ?>> repositoryMap = new HashMap<>();
    private ItemComponentTemplateFactory itemComponentTemplateFactory;

    public static DatabaseLoader dbManager;

    public static SessionFactory sessionFactory;

    public static ResourceSpotHighlightManager resourceSpotHighlightManager;

    @Override
    public void onEnable() {

        this.saveConfigFiles(configFilesPath);

        HikariDataSource datasource;

        datasource = DatabaseLoader.getDataSource(databaseConfig);

        FlywayMigrator.migrate(datasource);
        sessionFactory = HibernateUtil.buildSessionFactory(datasource);

        loadYamlFiles();
        initGlobalRegistry();
        NamespaceKeyManager.init(this);

        repositoryMap.put(Profile.class, new Repository<>(
                sessionFactory,
                ProfileEntity.class,
                new ProfileMapper(globalRegistry),
                ProfileEntity::new,
                "full-profile"
        ));

        repositoryMap.put(User.class, new Repository<>(
                sessionFactory,
                UserEntity.class,
                new UserMapper(globalRegistry.get(Profile.class)),
                UserEntity::new,
                null
        ));

        repositoryMap.put(ResourceSpot.class, new Repository<>(
                sessionFactory,
                ResourceSpotEntity.class,
                new ResourceSpotMapper(globalRegistry, this.getServer()),
                ResourceSpotEntity::new,
                null
        ));

        LoaderSupport.fromYamlConfiguration(
                "species",
                yamlMap.get(Species.class),
                "species",
                globalRegistry.get(Species.class),
                m -> new Species(
                        (Integer) m.get("ID"),
                        (String) m.get("name")
                )
        ).report(this.getLogger());

        LoaderSupport.fromYamlConfiguration(
                "trait",
                yamlMap.get(Trait.class),
                "traits",
                globalRegistry.get(Trait.class),
                m -> new Trait(
                        (Integer) m.get("ID"),
                        (String) m.get("name"),
                        (String) m.get("description")
                )
        ).report(this.getLogger());

        LoaderSupport.fromYamlConfiguration(
                "masterySpecializations",
                yamlMap.get(Mastery.class),
                "mastery_specializations",
                globalRegistry.get(MasterySpecialization.class),
                m -> new MasterySpecialization(
                        (Integer) m.get("ID"),
                        (String) m.get("name")
                )
        ).report(this.getLogger());

        LoaderSupport.fromYamlConfiguration(
                "mastery",
                yamlMap.get(Mastery.class),
                "masteries",
                globalRegistry.get(Mastery.class),
                m -> {
                    Mastery mastery = new Mastery(
                            (Integer) m.get("ID"),
                            (String) m.get("name")
                    );

                    Set<MasterySpecialization> masterySpecializations = ((List<Integer>) m.get("spe"))
                            .stream()
                            .map(id -> globalRegistry.get(MasterySpecialization.class).get(id))
                            .collect(Collectors.toSet());

                    mastery.setSpecializations(masterySpecializations);
                    return mastery;
                }
        ).report(this.getLogger());

        LoaderSupport.fromRepository(
                "profile",
                globalRegistry.get(Profile.class),
                (Repository<ProfileEntity, Profile>) repositoryMap.get(Profile.class)
        ).report(this.getLogger());

        LoaderSupport.fromRepository(
                "user",
                globalRegistry.get(User.class),
                (Repository<UserEntity, User>) repositoryMap.get(User.class)
        ).report(this.getLogger());

        LoaderSupport.fromRepository(
                "resourceSpot",
                globalRegistry.get(ResourceSpot.class),
                (Repository<ResourceSpotEntity, ResourceSpot>) repositoryMap.get(ResourceSpot.class)
        ).report(this.getLogger());

        itemComponentTemplateFactory = new ItemComponentTemplateFactory(globalRegistry);

        LoaderSupport.fromYamlConfiguration(
                "custom_item",
                yamlMap.get(CustomItemTemplate.class),
                "custom_items",
                globalRegistry.get(CustomItemTemplate.class),
                m -> {
                    CustomItemTemplate template = new CustomItemTemplate(
                            (Integer) m.get("ID"),
                            (String) m.get("short_name"),
                            (String) m.get("full_name"),
                            (String) m.get("description"),
                            Material.getMaterial((String) m.get("material")),
                            (String) m.get("texture")
                    );

                    Map<?,?> comps = (Map<?,?>) m.get("components");

                    if (comps == null) return template;

                    List<?> compKeys = comps.keySet().stream().toList();

                    for (int i=0; i<=compKeys.size(); i++) {
                        if (!(compKeys.get(i) instanceof String key))
                            throw new IllegalArgumentException("Component name should be a string");

                        if (!itemComponentTemplateFactory.contains(key))
                            throw new IllegalArgumentException("Unknown component name");

                        Map<?, ?> compConfig = (Map<?, ?>) m.get(key);

                        template.addItemComponentTemplate(itemComponentTemplateFactory.get(key, compConfig));
                    }

                    return template;
                }
        );

        File resourceSpotsFile = new File(this.getDataFolder(), "resource_spots.yml");

        resourceSpotHighlightManager = new ResourceSpotHighlightManager(this);

        //NamespacedKey

        CUSTOM_ITEM_ID_NK = new NamespacedKey(this, "custom_item_ID");
        CUSTOM_ITEM_QUALITY_ID_NK = new NamespacedKey(this, "custom_item_quality_ID");
        CUSTOM_ITEM_MASTERY_SPE_ID_NK = new NamespacedKey(this, "mastery_spe_ID");

        //Register listeners

        this.getServer().getPluginManager().registerEvents(new PlayerJoinEventListener(this), this);
        this.getServer().getPluginManager().registerEvents(new PlayerInteractRSEventListener(), this);

        //Command registration
        UserCommand.register();
        ProfileCommand.register();
        CustomItemCommand.register();
        ResourceSpotCommand.register();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private YamlConfiguration getConfigFile(String fileName) {
        return YamlConfiguration.loadConfiguration(new File(this.getDataFolder(), fileName));
    }

    private void loadYamlFiles() {
        yamlMap.put(CustomItemTemplate.class, getConfigFile("custom_items.yml"));
        yamlMap.put(Mastery.class, getConfigFile("masteries.yml"));
        yamlMap.put(Quality.class, getConfigFile("qualities.yml"));
        yamlMap.put(Species.class, getConfigFile("species.yml"));
        yamlMap.put(Trait.class, getConfigFile("traits.yml"));
    }

    private <T extends Identifiable> Registry<T> registryOf(String name, Consumer<Registry<T>> consumer) {
        Registry<T> registry = new Registry<>(name);
        consumer.accept(registry);
        return registry;
    }

    private void initGlobalRegistry() {
        globalRegistry.register(
                CustomItemTemplate.class,
                registryOf("customItem", r -> {
                    r.addIndex(CustomItemTemplate.BY_SHORT_NAME, new Index<>(CustomItemTemplate::getShortName));
                }));

        globalRegistry.register(
                Mastery.class,
                registryOf("mastery", r -> {
                    r.addIndex(Mastery.BY_NAME, new Index<>(Mastery::getName));
                }));

        globalRegistry.register(
                MasterySpecialization.class,
                registryOf("masterySpecialization", r -> {
                    r.addIndex(MasterySpecialization.BY_NAME, new Index<>(MasterySpecialization::name));
                }));

        globalRegistry.register(
                Quality.class,
                registryOf("quality", r -> {
                    r.addIndex(Quality.BY_NAME, new Index<>(Quality::name));
                }));

        globalRegistry.register(
                Species.class,
                registryOf("species", r -> {
                    r.addIndex(Species.BY_NAME, new Index<>(Species::name));
                }));

        globalRegistry.register(
                Trait.class,
                registryOf("trait", r -> {
                    r.addIndex(Trait.BY_NAME, new Index<>(Trait::getName));
                }));

        globalRegistry.register(
                ResourceSpot.class,
                registryOf("resourceSpot", r -> {
                    r.addIndex(ResourceSpot.BY_NAME, new Index<>(ResourceSpot::getName));
                    r.addIndex(ResourceSpot.BY_LOCATION, new Index<>(ResourceSpot::getLocation));
                }));

        globalRegistry.register(
                Profile.class,
                registryOf("profile", r -> {
                    r.addIndex(Profile.BY_NAME, new Index<>(Profile::getName));
                }));

        globalRegistry.register(
                User.class,
                registryOf("user", r -> {
                    r.addIndex(User.BY_MINECRAFT_NAME, new Index<>(User::getMinecraftName));
                    r.addIndex(User.BY_MINECRAFT_UUID, new Index<>(User::getMinecraftUUID));
                }));
    }

    private void saveConfigFiles(String[] configFilesPath) {
        for (String f : configFilesPath) {
            File file = new File(this.getDataFolder(), f);
            if (!file.exists()) {
                saveResource(f, false);
            }
        }
    }
}
