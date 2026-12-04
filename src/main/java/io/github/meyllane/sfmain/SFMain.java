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
import io.github.meyllane.sfmain.application.registries.ConfigRegistry;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.application.registries.Index;
import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.commands.CustomItemCommand;
import io.github.meyllane.sfmain.commands.ProfileCommand;
import io.github.meyllane.sfmain.commands.ResourceSpotCommand;
import io.github.meyllane.sfmain.commands.UserCommand;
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
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SFMain extends JavaPlugin {
    private ConfigRegistry configRegistry;
    private final GlobalRegistry globalRegistry = new GlobalRegistry();
    private final HashMap<Class<?>, Repository<?, ?>> repositoryMap = new HashMap<>();

    protected SessionFactory sessionFactory;

    @Override
    public void onEnable() {
        configRegistry = new ConfigRegistry(this.getDataFolder(), s -> saveResource(s, false));

        sessionFactory = createSessionFactory(configRegistry.get(HikariDataSource.class));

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
                configRegistry.get(Species.class),
                "species",
                globalRegistry.get(Species.class),
                Species::fromMap
        ).report(this.getLogger());

        LoaderSupport.fromYamlConfiguration(
                "trait",
                configRegistry.get(Trait.class),
                "traits",
                globalRegistry.get(Trait.class),
                Trait::fromMap
        ).report(this.getLogger());

        LoaderSupport.fromYamlConfiguration(
                "quality",
                configRegistry.get(Quality.class),
                "qualities",
                globalRegistry.get(Quality.class),
                Quality::fromMap
        );

        LoaderSupport.fromYamlConfiguration(
                "masterySpecializations",
                configRegistry.get(Mastery.class),
                "mastery_specializations",
                globalRegistry.get(MasterySpecialization.class),
                MasterySpecialization::fromMap
        ).report(this.getLogger());

        LoaderSupport.fromYamlConfiguration(
                "mastery",
                configRegistry.get(Mastery.class),
                "masteries",
                globalRegistry.get(Mastery.class),
                m -> Mastery.fromMap(m, globalRegistry)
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

        LoaderSupport.fromYamlConfiguration(
                "custom_item",
                configRegistry.get(CustomItemTemplate.class),
                "custom_items",
                globalRegistry.get(CustomItemTemplate.class),
                m -> CustomItemTemplate.fromMap(m, globalRegistry)
        );

        //Register listeners

        this.getServer().getPluginManager().registerEvents(new PlayerJoinEventListener(
                this,
                globalRegistry.get(User.class),
                (Repository<UserEntity, User>) repositoryMap.get(User.class)
        ), this);

        this.getServer().getPluginManager().registerEvents(new PlayerInteractRSEventListener(
                globalRegistry,
                (Repository<ProfileEntity, Profile>) repositoryMap.get(Profile.class)
        ), this);

        //Command registration
        new ProfileCommand(
                globalRegistry,
                (Repository<ProfileEntity, Profile>) repositoryMap.get(Profile.class),
                this.getServer().getScheduler())
                .register();

        new UserCommand(
                globalRegistry,
                this.getServer().getScheduler(),
                (Repository<UserEntity, User>) repositoryMap.get(User.class),
                this.getServer())
                .register();

        new ResourceSpotCommand(
                globalRegistry,
                (Repository<ResourceSpotEntity, ResourceSpot>) repositoryMap.get(ResourceSpot.class),
                this.getServer().getScheduler(),
                new ResourceSpotHighlightManager(this))
                .register();

        new CustomItemCommand(globalRegistry).register();
    }

    @Override
    public void onDisable() {
        sessionFactory.close();
    }

    protected SessionFactory createSessionFactory(YamlConfiguration databaseConfiguration) {
        HikariDataSource source = DatabaseLoader.getDataSource(databaseConfiguration);
        FlywayMigrator.migrate(source);
        return HibernateUtil.buildSessionFactory(source);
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
}
