
package id.vortexworld.vortexsettings;

import id.vortexworld.vortexsettings.chat.ChatListener;
import id.vortexworld.vortexsettings.chat.PrivateMessageManager;
import id.vortexworld.vortexsettings.chat.PublicChatManager;
import id.vortexworld.vortexsettings.command.CommandManager;
import id.vortexworld.vortexsettings.config.ConfigManager;
import id.vortexworld.vortexsettings.database.DatabaseManager;
import id.vortexworld.vortexsettings.database.PlayerRepository;
import id.vortexworld.vortexsettings.gui.GUIListener;
import id.vortexworld.vortexsettings.gui.GUIManager;
import id.vortexworld.vortexsettings.listener.PlayerJoinListener;
import id.vortexworld.vortexsettings.listener.PlayerQuitListener;
import id.vortexworld.vortexsettings.manager.MenuCommandManager;
import id.vortexworld.vortexsettings.manager.SettingsManager;
import id.vortexworld.vortexsettings.mobs.MobListener;
import id.vortexworld.vortexsettings.mobs.MobManager;
import id.vortexworld.vortexsettings.tpa.TpaListener;
import id.vortexworld.vortexsettings.tpa.TpaManager;

import org.bukkit.plugin.java.JavaPlugin;

public final class VortexSettings extends JavaPlugin {

    private static VortexSettings instance;

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private PlayerRepository playerRepository;
    private SettingsManager settingsManager;
    private MenuCommandManager menuCommandManager;
    private MobManager mobManager;
    private GUIManager guiManager;
    private CommandManager commandManager;
    private PublicChatManager publicChatManager;
    private PrivateMessageManager privateMessageManager;
    private TpaManager tpaManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        saveResourceIfMissing("messages.yml");
        saveResourceIfMissing("gui.yml");
        saveResourceIfMissing("commands.yml");
        saveResourceIfMissing("database.yml");
        saveResourceIfMissing("menu-commands.yml");

        configManager = new ConfigManager(this);
        configManager.loadAll();

        databaseManager = new DatabaseManager(this);

        if (!databaseManager.connect()) {
            getLogger().severe("Database connection failed.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        playerRepository = new PlayerRepository(databaseManager);

        try {
            playerRepository.createTables();
        } catch (Exception exception) {
            getLogger().severe("Database initialization failed.");
            exception.printStackTrace();

            databaseManager.close();

            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        settingsManager = new SettingsManager(this);
        menuCommandManager = new MenuCommandManager(this);
        mobManager = new MobManager(this);
        guiManager = new GUIManager(this);
        commandManager = new CommandManager(this);

        publicChatManager = new PublicChatManager(this);
        privateMessageManager = new PrivateMessageManager(this);
        tpaManager = new TpaManager(this);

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

        getServer().getPluginManager().registerEvents(
                new GUIListener(this, guiManager, mobManager),
                this
        );

        getServer().getPluginManager().registerEvents(
                new ChatListener(publicChatManager),
                this
        );

        getServer().getPluginManager().registerEvents(
                new TpaListener(tpaManager),
                this
        );

        commandManager.registerCommands(
                guiManager,
                privateMessageManager,
                tpaManager
        );

        getServer().getOnlinePlayers().forEach(
                settingsManager::loadPlayer
        );

        getLogger().info("--------------------------------");
        getLogger().info("VortexSettings enabled!");
        getLogger().info("Developer: Vortex Teams");
        getLogger().info("Database: SQLite");
        getLogger().info("Settings GUI: Enabled");
        getLogger().info("Menu Command System: Enabled");
        getLogger().info("Mob protection: Enabled");
        getLogger().info("Public Chat: Enabled");
        getLogger().info("Private Message: Enabled");
        getLogger().info("TPA System: Enabled");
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

    public MenuCommandManager getMenuCommandManager() {
        return menuCommandManager;
    }

    public MobManager getMobManager() {
        return mobManager;
    }

    public GUIManager getGuiManager() {
        return guiManager;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public PublicChatManager getPublicChatManager() {
        return publicChatManager;
    }

    public PrivateMessageManager getPrivateMessageManager() {
        return privateMessageManager;
    }

    public TpaManager getTpaManager() {
        return tpaManager;
    }
}
