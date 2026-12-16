package io.github.meyllane.sfmain.application.loaders.support;

import io.github.meyllane.sfmain.application.registries.Registry;
import io.github.meyllane.sfmain.application.utils.Identifiable;
import io.github.meyllane.sfmain.persistence.database.repositories.Repository;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class LoaderSupport {
    public static <T extends Identifiable> LoadReport fromYamlConfiguration(
            String label,
            YamlConfiguration config,
            String stringPath,
            Registry<T> registry,
            Function<Map<?, ?>, T> parser
    ) {
        LoadReport loadReport = new LoadReport(label);
        List<Map<?, ?>> elements = config.getMapList(stringPath);

        for (int i = 0; i <= elements.size()-1; i++) {
            try {
                T object = parser.apply(elements.get(i));
                registry.register(object);
                loadReport.loaded();
            } catch (Exception e) {
                loadReport.logError(i, e.getMessage());
            }
        }

        return loadReport;
    }

    public static <E, T extends Identifiable> LoadReport fromRepository(
            String label,
            Registry<T> registry,
            Repository<E, T> repository
    ) {
        LoadReport loadReport = new LoadReport(label);

        repository.getAll().forEach(elem -> {
            try {
                registry.register(elem);
                loadReport.loaded();
            } catch (Exception e) {
                loadReport.logError(elem.getId(), e.getMessage());
            }
        });

        return loadReport;
    }
}
