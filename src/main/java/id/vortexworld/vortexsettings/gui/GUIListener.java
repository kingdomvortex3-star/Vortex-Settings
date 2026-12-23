
package id.vortexworld.vortexsettings.gui;

import id.vortexworld.vortexsettings.VortexSettings;
import id.vortexworld.vortexsettings.mobs.MobManager;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class GUIListener implements Listener {

    private final VortexSettings plugin;
    private final GUIManager guiManager;
    private final MobManager mobManager;

    public GUIListener(
            VortexSettings plugin,
            GUIManager guiManager,
            MobManager mobManager
    ) {
        this.plugin = plugin;
        this.guiManager = guiManager;
        this.mobManager = mobManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!(event.getInventory().getHolder()
                instanceof SettingsMenuHolder holder)) {
            return;
        }

        event.setCancelled(true);

        if (!holder.getMenu().equals("main")) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot < 0 || slot >= event.getInventory().getSize()) {
            return;
        }

        String key = getItemKey(slot);

        if (key == null) {
            return;
        }

        if (!plugin.getMenuCommandManager().isEnabled(key)) {
            player.sendMessage(
                    guiManager.color("&cMenu ini sedang dinonaktifkan.")
            );
            return;
        }

        if (plugin.getMenuCommandManager().execute(player, key)) {
            return;
        }

        switch (key) {
            case "public-chat" ->
                    toggle(player, "public_chat", "Public Chat");

            case "private-messages" ->
                    toggle(player, "private_messages", "Private Message");

            case "tpa" ->
                    toggle(player, "tpa_requests", "TPA Requests");

            case "mobs" -> {
                boolean disabled = mobManager.toggle(player);

                sendToggleMessage(
                        player,
                        "Mob Disabled",
                        disabled
                );
            }

            case "notifications" ->
                    toggle(player, "notifications", "Notifications");

            case "scoreboard" ->
                    toggle(player, "scoreboard", "Scoreboard");

            case "sounds" ->
                    toggle(player, "sounds", "Sounds");

            case "auction" ->
                    toggle(player, "auction_notifications", "Auction");

            case "payments" ->
                    toggle(player, "payment_notifications", "Payments");

            case "baltop" ->
                    player.sendMessage(
                            guiManager.color(
                                    "&cBaltop belum tersedia. Atur action COMMAND untuk memakai plugin leaderboard lain."
                            )
                    );

            case "homes" ->
                    player.sendMessage(
                            guiManager.color(
                                    "&cHome System belum tersedia pada versi ini. Kamu bisa menghubungkannya melalui action COMMAND."
                            )
                    );

            case "teams" ->
                    player.sendMessage(
                            guiManager.color(
                                    "&cTeams System belum tersedia pada versi ini. Kamu bisa menghubungkannya melalui action COMMAND."
                            )
                    );

            case "close" -> {
                player.closeInventory();
                return;
            }

            default -> {
                return;
            }
        }

        if (player.isOnline()) {
            guiManager.openMain(player);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder()
                instanceof SettingsMenuHolder) {
            event.setCancelled(true);
        }
    }

    private void toggle(
            Player player,
            String setting,
            String displayName
    ) {
        boolean enabled = plugin.getSettingsManager()
                .toggleSetting(player, setting);

        sendToggleMessage(player, displayName, enabled);
    }

    private void sendToggleMessage(
            Player player,
            String setting,
            boolean enabled
    ) {
        String path = enabled
                ? "settings.enabled"
                : "settings.disabled";

        String prefix = plugin.getConfigManager()
                .get("messages.yml")
                .getString("prefix", "");

        String message = plugin.getConfigManager()
                .get("messages.yml")
                .getString(
                        path,
                        "%prefix%&f%setting%: %status%"
                );

        message = message
                .replace("%prefix%", prefix)
                .replace("%setting%", setting)
                .replace("%status%", enabled ? "&aON" : "&cOFF");

        player.sendMessage(guiManager.color(message));
    }

    private String getItemKey(int slot) {
        ConfigurationSection items =
                plugin.getConfigManager()
                        .get("gui.yml")
                        .getConfigurationSection("main.items");

        if (items == null) {
            return null;
        }

        for (String key : items.getKeys(false)) {
            ConfigurationSection section =
                    items.getConfigurationSection(key);

            if (section != null
                    && section.getInt("slot", -1) == slot) {
                return key;
            }
        }

        return null;
    }
}
