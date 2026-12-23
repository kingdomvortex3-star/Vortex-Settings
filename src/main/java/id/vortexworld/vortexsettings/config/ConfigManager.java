
package id.vortexworld.vortexsettings.config;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final VortexSettings plugin;

    private final Map<String, FileConfiguration> configurations =
            new HashMap<>();

    private final Map<String, File> files = new HashMap<>();

    public ConfigManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        load("messages.yml");
        load("gui.yml");
        load("commands.yml");
        load("database.yml");
        load("menu-commands.yml");
    }

    public void load(String name) {
        File file = new File(plugin.getDataFolder(), name);

        if (!file.exists()) {
            plugin.saveResource(name, false);
        }

        files.put(name, file);

        configurations.put(
                name,
                YamlConfiguration.loadConfiguration(file)
        );
    }

    public FileConfiguration get(String name) {
        return configurations.get(name);
    }

    public void reloadAll() {
        configurations.clear();
        files.clear();

        plugin.reloadConfig();
        loadAll();
    }

    public void reload(String name) {
        load(name);
    }

    public void save(String name) {
        FileConfiguration configuration = configurations.get(name);
        File file = files.get(name);

        if (configuration == null || file == null) {
            return;
        }

        try {
            configuration.save(file);
        } catch (Exception exception) {
            plugin.getLogger().severe(
                    "Could not save " + name + ": "
                            + exception.getMessage()
            );
        }
    }
}
