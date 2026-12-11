package io.github.meyllane.sfmain.persistence.database;

import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.SFMain;
import org.flywaydb.core.Flyway;

import java.util.logging.Level;

public class FlywayMigrator {
    public static void migrate(ClassLoader loader, HikariDataSource dataSource) {
        Flyway.configure(loader)
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();
    }
}
