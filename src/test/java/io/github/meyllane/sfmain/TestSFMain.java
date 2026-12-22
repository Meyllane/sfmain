package io.github.meyllane.sfmain;

import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.managers.ResourceSpotHighlightManager;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.hibernate.SessionFactory;

import java.util.UUID;

public class TestSFMain extends SFMain {
    @Override
    protected ResourceSpotHighlightManager createRSHManager() {
        return null;
    }

    public SessionFactory getSessionFactory() {
        return this.sessionFactory;
    }

    public GlobalRegistry getGlobalRegistry() {
        return this.globalRegistry;
    }

    public void setGlobalRegistry(GlobalRegistry reg) {
        this.globalRegistry = reg;
    }

    @Override
    protected void initDB() {
        UUID uuid = UUID.randomUUID();
        this.source = DatabaseFactory.createDataSource(
                "jdbc:h2:mem:test" + uuid + ";MODE=MySQL",
                "root",
                ""
        );

        this.sessionFactory = DatabaseFactory.createSessionFactory(this.source, this.getClassLoader());
    }
}
