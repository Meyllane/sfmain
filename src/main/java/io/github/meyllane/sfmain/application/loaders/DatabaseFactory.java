package io.github.meyllane.sfmain.application.loaders;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.persistence.database.FlywayMigrator;
import io.github.meyllane.sfmain.persistence.database.HibernateUtil;
import org.bukkit.configuration.file.YamlConfiguration;
import org.hibernate.SessionFactory;

public class DatabaseFactory {
    public static SessionFactory create(YamlConfiguration databaseConfig, SFMain plugin) throws IllegalStateException {
        String url = databaseConfig.getString("url");
        String user = databaseConfig.getString("user");
        String password = databaseConfig.getString("password");

        if (user == null || user.isEmpty()) throw new IllegalStateException(ErrorMessage.get("database_factory.invalid_user"));
        if (password == null) throw new IllegalStateException(ErrorMessage.get("database_factory.invalid_password"));
        if (url == null || url.isEmpty()) throw new IllegalStateException(ErrorMessage.get("database_factory.invalid_url"));

        return create(url, user, password, plugin);
    }

    public static SessionFactory create(String url, String username, String password, SFMain plugin) {
        HikariConfig config = new HikariConfig();

        config.setUsername(username);
        config.setPassword(password);
        config.setJdbcUrl(url);

        HikariDataSource source = new HikariDataSource(config);

        FlywayMigrator migrator = new FlywayMigrator(plugin);
        migrator.migrate(source);
        return HibernateUtil.buildSessionFactory(source);
    }
}
