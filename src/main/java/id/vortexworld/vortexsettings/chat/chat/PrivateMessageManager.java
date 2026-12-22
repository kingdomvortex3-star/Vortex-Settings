
package id.vortexworld.vortexsettings.chat;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PrivateMessageManager {

    private final VortexSettings plugin;

    private final Map<UUID, UUID> lastMessages =
            new ConcurrentHashMap<>();

    public PrivateMessageManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public boolean canReceive(Player player) {
        return plugin.getSettingsManager().getSetting(
                player,
                "private_messages"
        );
    }

    public void send(Player sender, Player target, String message) {
        if (sender.equals(target)) {
            sender.sendMessage(color("&cKamu tidak bisa mengirim pesan kepada diri sendiri."));
            return;
        }

        if (!canReceive(target)) {
            sender.sendMessage(color(
                    "&cPemain tersebut menonaktifkan Private Message."
            ));
            return;
        }

        if (message == null || message.isBlank()) {
            sender.sendMessage(color("&cPesan tidak boleh kosong."));
            return;
        }

        sender.sendMessage(
                color("&8[&dKepada " + target.getName() + "&8] &f" + message)
        );

        target.sendMessage(
                color("&8[&dDari " + sender.getName() + "&8] &f" + message)
        );

        lastMessages.put(sender.getUniqueId(), target.getUniqueId());
        lastMessages.put(target.getUniqueId(), sender.getUniqueId());
    }

    public Player getReplyTarget(Player player) {
        UUID targetUUID = lastMessages.get(player.getUniqueId());

        if (targetUUID == null) {
            return null;
        }

        return plugin.getServer().getPlayer(targetUUID);
    }

    public void clear(Player player) {
        UUID uuid = player.getUniqueId();

        lastMessages.remove(uuid);
        lastMessages.entrySet().removeIf(
                entry -> entry.getValue().equals(uuid)
        );
    }

    private String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes(
                '&',
                text
        );
    }
}
