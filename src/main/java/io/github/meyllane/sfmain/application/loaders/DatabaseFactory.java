package io.github.meyllane.sfmain.application.loaders;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.FlywayMigrator;
import jakarta.persistence.Entity;
import org.bukkit.configuration.file.YamlConfiguration;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;

public class DatabaseFactory {
    public static SessionFactory createSessionFactory(HikariDataSource source, ClassLoader loader) {
        FlywayMigrator.migrate(loader, source);

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting(AvailableSettings.JAKARTA_JTA_DATASOURCE, source)
                .build();


        MetadataSources cfg = new MetadataSources(registry);

        try (ScanResult scanResult = new ClassGraph()
                .enableAllInfo()
                .acceptPackages("io.github.meyllane.sfmain.persistence.database.entities")
                .scan()
        ) {
            for (ClassInfo info : scanResult.getClassesWithAnnotation(Entity.class)) {
                Class<?> cl = info.loadClass();
                cfg.addAnnotatedClass(cl);
            }
        }

        return cfg
                .buildMetadata()
                .buildSessionFactory();
    }

    public static HikariDataSource createDataSource(String url, String username, String password) {
        HikariConfig config = new HikariConfig();

        config.setUsername(username);
        config.setPassword(password);
        config.setJdbcUrl(url);

        return new HikariDataSource(config);
    }

    public static HikariDataSource createDataSource(YamlConfiguration databaseConfig) {
        String url = databaseConfig.getString("url");
        String user = databaseConfig.getString("user");
        String password = databaseConfig.getString("password");

        if (user == null || user.isEmpty()) throw new IllegalStateException(ErrorMessage.get("database_factory.invalid_user"));
        if (password == null) throw new IllegalStateException(ErrorMessage.get("database_factory.invalid_password"));
        if (url == null || url.isEmpty()) throw new IllegalStateException(ErrorMessage.get("database_factory.invalid_url"));

        return createDataSource(url, user, password);
    }
}
