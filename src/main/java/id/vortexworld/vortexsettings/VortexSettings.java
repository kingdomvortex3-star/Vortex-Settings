
package id.vortexworld.vortexsettings;

import id.vortexworld.vortexsettings.config.ConfigManager;
import id.vortexworld.vortexsettings.database.DatabaseManager;
import id.vortexworld.vortexsettings.database.PlayerRepository;
import id.vortexworld.vortexsettings.listener.PlayerJoinListener;
import id.vortexworld.vortexsettings.listener.PlayerQuitListener;
import id.vortexworld.vortexsettings.manager.SettingsManager;
import id.vortexworld.vortexsettings.mobs.MobListener;
import id.vortexworld.vortexsettings.mobs.MobManager;

import org.bukkit.plugin.java.JavaPlugin;

public final class VortexSettings extends JavaPlugin {

    private static VortexSettings instance;

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private PlayerRepository playerRepository;
    private SettingsManager settingsManager;
    private MobManager mobManager;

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
            getLogger().severe("Database connection failed. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        playerRepository = new PlayerRepository(databaseManager);

        try {
            playerRepository.createTables();
        } catch (Exception exception) {
            getLogger().severe("Failed to initialize database tables.");
            exception.printStackTrace();
            databaseManager.close();
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        settingsManager = new SettingsManager(this);
        mobManager = new MobManager(this);

        getServer().getPluginManager().registerEvents(
                new PlayerJoinListener(settingsManager),
                this
        );

        getServer().getPluginManager().registerEvents(
                new PlayerQuitListener(settingsManager),
                this
        );

        getServer().getPluginManager().registerEvents(
                new MobListener(mobManager),
                this
        );

        // Load players who are already online during plugin reload.
        getServer().getOnlinePlayers().forEach(settingsManager::loadPlayer);

        getLogger().info("--------------------------------");
        getLogger().info("VortexSettings enabled!");
        getLogger().info("Developer: Vortex Teams");
        getLogger().info("Database: SQLite");
        getLogger().info("Mob protection: Enabled");
        getLogger().info("--------------------------------");
    }

    @Override
    public void onDisable() {
        if (settingsManager != null) {
            settingsManager.clearCache();
        }

        if (databaseManager != null) {
            databaseManager.close();
        }

        if (instance == this) {
            instance = null;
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

    public MobManager getMobManager() {
        return mobManager;
    }
}
