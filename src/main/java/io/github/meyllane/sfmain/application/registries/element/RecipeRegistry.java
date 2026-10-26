package io.github.meyllane.sfmain.application.registries.element;

import io.github.meyllane.sfmain.domain.elements.Recipe;
import org.bukkit.configuration.file.YamlConfiguration;
import org.yaml.snakeyaml.Yaml;

import java.util.HashMap;

public class RecipeRegistry {
    private HashMap<Integer, Recipe> byID = new HashMap<>();
    private YamlConfiguration config;

    public RecipeRegistry(YamlConfiguration config) {
        this.config = config;
    }

}
