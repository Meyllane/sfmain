package io.github.meyllane.sfmain.application.registries;

import io.github.meyllane.sfmain.application.descriptors.Trait;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigRegistryTest {

    private final Map<Class<?>, String> files = Map.of(
            Trait.class, "traits.yml"
    );

    @Test
    @DisplayName("Saves a config YAML if it does not already exist")
    void saveFile(@TempDir Path path) throws IOException {
        ConfigRegistry configRegistry = new ConfigRegistry(path.toFile(), files, f -> {
            try {
                Files.writeString(path.resolve(f), "traits: {}");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        assertTrue(new File(path.toFile(), "traits.yml").exists());
        assertNotNull(configRegistry.get(Trait.class));
        assertTrue(configRegistry.get(Trait.class).isConfigurationSection("traits"));
    }

    @Test
    @DisplayName("Does not overwrite an already existing config file")
    void doesNotOverwrite(@TempDir Path path) throws IOException {
        Files.writeString(path.resolve(files.get(Trait.class)), "traits: {}");

        ConfigRegistry configRegistry = new ConfigRegistry(path.toFile(), files, f -> {
            try {
                Files.writeString(path.resolve(f), "nottraits: {}");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        assertTrue(new File(path.toFile(), "traits.yml").exists());
        assertNotNull(configRegistry.get(Trait.class));
        assertTrue(configRegistry.get(Trait.class).isConfigurationSection("traits"));
    }
}