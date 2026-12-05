package io.github.meyllane.sfmain.application.registries;

import com.zaxxer.hikari.HikariDataSource;
import io.github.meyllane.sfmain.application.descriptors.Mastery;
import io.github.meyllane.sfmain.application.descriptors.Quality;
import io.github.meyllane.sfmain.application.descriptors.Species;
import io.github.meyllane.sfmain.application.descriptors.Trait;
import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.utils.ConfigFiles;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class ConfigRegistry {
    private final HashMap<Class<?>, YamlConfiguration> yamlMap = new HashMap<>();

    public ConfigRegistry(File dataFolder, Map<Class<?>, String> files, Consumer<String> saveDefault) {
        for (Map.Entry<Class<?>, String> entry : files.entrySet()) {
            File file = new File(dataFolder, entry.getValue());
            if (!file.exists()) {
                saveDefault.accept(entry.getValue());
            }
            yamlMap.put(entry.getKey(), YamlConfiguration.loadConfiguration(file));
        }
    }

    public <T> YamlConfiguration get(Class<T> type) {
        return yamlMap.get(type);
    }
}
