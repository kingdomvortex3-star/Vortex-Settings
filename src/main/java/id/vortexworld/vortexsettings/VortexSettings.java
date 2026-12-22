
package id.vortexworld.vortexsettings;

import id.vortexworld.vortexsettings.config.ConfigManager;
import id.vortexworld.vortexsettings.database.DatabaseManager;
import id.vortexworld.vortexsettings.database.PlayerRepository;
import id.vortexworld.vortexsettings.manager.SettingsManager;

import org.bukkit.plugin.java.JavaPlugin;

public final class VortexSettings extends JavaPlugin {

    private static VortexSettings instance;

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private PlayerRepository playerRepository;
    private SettingsManager settingsManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        saveResourceIfMissing("messages.yml");
        saveResourceIfMissing("gui.yml");
        saveResourceIfMissing("commands.yml");
        saveResourceIfMissing("database.yml");

        configManager = new ConfigManager(this);
        configManager.loadAll();

        databaseManager = new DatabaseManager(this);

        if (!databaseManager.connect()) {
            getLogger().severe("Database connection failed!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        playerRepository = new PlayerRepository(databaseManager);
        playerRepository.createTables();

        settingsManager = new SettingsManager(this);

        getLogger().info("VortexSettings enabled successfully!");
        getLogger().info("Developer: Vortex Teams");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }

        getLogger().info("VortexSettings disabled.");
    }

    private void saveResourceIfMissing(String file) {
        if (!getDataFolder().toPath().resolve(file).toFile().exists()) {
            saveResource(file, false);
        }
    }

    public static VortexSettings getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public PlayerRepository getPlayerRepository() {
        return playerRepository;
    }

    public SettingsManager getSettingsManager() {
        return settingsManager;
    }
}
