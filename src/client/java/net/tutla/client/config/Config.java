package net.tutla.client.config;

import net.fabricmc.loader.api.FabricLoader;
import net.tutla.TutlaClient;
import net.tutla.client.Module;
import net.tutla.client.TutlaClientInitializer;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Module settings, kept in config/tutlaclient.properties. */
public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("tutlaclient.properties");

    /** Where settings were kept while the menu was made with ImproperUI. Only read, when there is no FILE yet. */
    private static final Path LEGACY_FILE = FabricLoader.getInstance().getGameDir()
            .resolve(".improper-ui/configs/tutlaclient/config.properties");

    private static final Properties properties = new Properties();

    public static void loadAll(){
        Path file = Files.exists(FILE) ? FILE : LEGACY_FILE;
        properties.clear();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                TutlaClient.LOGGER.error("Could not read {}", file, e);
            }
        }

        for (Module module : TutlaClientInitializer.getModules().values()) {
            if (module.configType == ConfigType.BOOLEAN) {
                module.setEnabled(Boolean.parseBoolean(properties.getProperty(module.configName, "false").trim()));
            }
        }
    }

    public static void saveAll(){
        for (Module module : TutlaClientInitializer.getModules().values()) {
            if (module.configType == ConfigType.BOOLEAN) {
                properties.setProperty(module.configName, String.valueOf(module.isEnabled()));
            }
        }

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "TutlaClient settings");
            }
        } catch (IOException e) {
            TutlaClient.LOGGER.error("Could not save {}", FILE, e);
        }
    }
}
