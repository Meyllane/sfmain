package io.github.meyllane.sfmain.utils;

import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.Species;
import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import org.hibernate.SessionFactory;

import java.util.Map;

public class ConfigFiles {
    public static final Map<Class<?>, String> files = Map.of(
            CustomItemTemplate.class, "custom_items.yml",
            Mastery.class, "masteries.yml",
            Quality.class, "qualities.yml",
            Species.class, "species.yml",
            Trait.class, "traits.yml",
            HikariDataSource.class, "database.yml"
    );
}
