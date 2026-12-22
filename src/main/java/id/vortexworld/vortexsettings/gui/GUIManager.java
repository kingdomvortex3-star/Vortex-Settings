
package id.vortexworld.vortexsettings.gui;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class GUIManager {

    private final VortexSettings plugin;

    public GUIManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        new MainSettingsGUI(plugin, this).open(player);
    }

    public Inventory createInventory(
            String menu,
            String title,
            int rows
    ) {
        int safeRows = Math.max(1, Math.min(6, rows));

        return Bukkit.createInventory(
                new SettingsMenuHolder(menu),
                safeRows * 9,
                color(title)
        );
    }

    public ItemStack createItem(
            String materialName,
            String name,
            List<String> lore
    ) {
        Material material = Material.matchMaterial(materialName);

        if (material == null || !material.isItem()) {
            material = Material.BARRIER;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(color(name));

            List<String> coloredLore = new ArrayList<>();

            for (String line : lore) {
                coloredLore.add(color(line));
            }

            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }

        return item;
    }

    public String color(String text) {
        if (text == null) {
            return "";
        }

        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public String getStatus(Player player, String setting) {
        boolean enabled = plugin.getSettingsManager()
                .getSetting(player, setting);

        return enabled ? "&aᴏɴ" : "&cᴏꜰꜰ";
    }

    public ConfigurationSection getMainItems() {
        return plugin.getConfigManager()
                .get("gui.yml")
                .getConfigurationSection("main.items");
    }

    public VortexSettings getPlugin() {
        return plugin;
    }
}
