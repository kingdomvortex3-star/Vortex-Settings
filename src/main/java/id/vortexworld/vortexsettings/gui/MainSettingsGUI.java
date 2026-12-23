
package id.vortexworld.vortexsettings.gui;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;

public class MainSettingsGUI {

    private final VortexSettings plugin;
    private final GUIManager guiManager;

    public MainSettingsGUI(
            VortexSettings plugin,
            GUIManager guiManager
    ) {
        this.plugin = plugin;
        this.guiManager = guiManager;
    }

    public void open(Player player) {
        var config = plugin.getConfigManager().get("gui.yml");

        if (config == null) {
            player.sendMessage("&cGUI configuration tidak ditemukan.");
            return;
        }

        String title = config.getString(
                "main.title",
                "&8Vortex Settings"
        );

        int rows = config.getInt("main.rows", 6);

        Inventory inventory = guiManager.createInventory(
                "main",
                title,
                rows
        );

        ConfigurationSection items =
                config.getConfigurationSection("main.items");

        if (items != null) {
            for (String key : items.getKeys(false)) {

                // Sembunyikan menu yang dinonaktifkan.
                if (!plugin.getMenuCommandManager().isEnabled(key)) {
                    continue;
                }

                ConfigurationSection section =
                        items.getConfigurationSection(key);

                if (section == null) {
                    continue;
                }

                int slot = section.getInt("slot", -1);

                if (slot < 0 || slot >= inventory.getSize()) {
                    continue;
                }

                String material = section.getString(
                        "material",
                        "BARRIER"
                );

                String name = section.getString(
                        "name",
                        "&cUnknown"
                );

                List<String> lore = new ArrayList<>(
                        section.getStringList("lore")
                );

                lore.replaceAll(line ->
                        replacePlaceholders(player, key, line)
                );

                name = replacePlaceholders(player, key, name);

                inventory.setItem(
                        slot,
                        guiManager.createItem(material, name, lore)
                );
            }
        }

        player.openInventory(inventory);
    }

    private String replacePlaceholders(
            Player player,
            String key,
            String text
    ) {
        String setting = getSettingName(key);

        if (setting != null) {
            text = text.replace(
                    "%status%",
                    guiManager.getStatus(player, setting)
            );
        }

        text = text.replace(
                "%radius%",
                String.valueOf(plugin.getMobManager().getRadius())
        );

        text = text.replace(
                "%player%",
                player.getName()
        );

        text = text.replace(
                "{player}",
                player.getName()
        );

        return text;
    }

    private String getSettingName(String key) {
        return switch (key) {
            case "public-chat" -> "public_chat";
            case "private-messages" -> "private_messages";
            case "tpa" -> "tpa_requests";
            case "mobs" -> "mobs_disabled";
            case "notifications" -> "notifications";
            case "scoreboard" -> "scoreboard";
            case "sounds" -> "sounds";
            case "auction" -> "auction_notifications";
            case "payments" -> "payment_notifications";
            default -> null;
        };
    }
}
