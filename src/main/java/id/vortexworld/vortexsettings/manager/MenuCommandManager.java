
package id.vortexworld.vortexsettings.manager;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class MenuCommandManager {

    private final VortexSettings plugin;

    public MenuCommandManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    private ConfigurationSection getMenu(String key) {
        if (plugin.getConfigManager().get("menu-commands.yml") == null) {
            return null;
        }

        return plugin.getConfigManager()
                .get("menu-commands.yml")
                .getConfigurationSection("settings-menu." + key);
    }

    public boolean isEnabled(String key) {
        ConfigurationSection section = getMenu(key);

        return section == null || section.getBoolean("enabled", true);
    }

    public boolean isCommandMode(String key) {
        ConfigurationSection section = getMenu(key);

        if (section == null) {
            return false;
        }

        return section.getString("action", "INTERNAL")
                .equalsIgnoreCase("COMMAND");
    }

    public boolean execute(Player player, String key) {
        ConfigurationSection section = getMenu(key);

        if (section == null) {
            return false;
        }

        if (!section.getBoolean("enabled", true)) {
            player.sendMessage(color(
                    "&cMenu ini sedang dinonaktifkan."
            ));
            return true;
        }

        String action = section.getString("action", "INTERNAL");

        if (!action.equalsIgnoreCase("COMMAND")) {
            return false;
        }

        String command = section.getString("command", "").trim();

        if (command.isEmpty()) {
            player.sendMessage(color(
                    "&cCommand untuk menu ini belum dikonfigurasi."
            ));
            return true;
        }

        command = command
                .replace("{player}", player.getName())
                .replace("{uuid}", player.getUniqueId().toString())
                .replace("{world}", player.getWorld().getName());

        if (command.startsWith("/")) {
            command = command.substring(1);
        }

        String executor = section.getString("executor", "PLAYER");

        boolean closeInventory = section.getBoolean(
                "close-inventory",
                true
        );

        if (closeInventory) {
            player.closeInventory();
        }

        if (executor.equalsIgnoreCase("CONSOLE")) {
            Bukkit.dispatchCommand(
                    Bukkit.getConsoleSender(),
                    command
            );
        } else {
            player.performCommand(command);
        }

        return true;
    }

    private String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes(
                '&',
                text
        );
    }
}
