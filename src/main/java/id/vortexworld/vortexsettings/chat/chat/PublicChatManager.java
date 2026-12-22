
package id.vortexworld.vortexsettings.chat;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public class PublicChatManager {

    private final VortexSettings plugin;

    public PublicChatManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public boolean canReceive(Player player) {
        return plugin.getSettingsManager().getSetting(
                player,
                "public_chat"
        );
    }

    public Collection<? extends Player> getViewers() {
        return plugin.getServer().getOnlinePlayers().stream()
                .filter(this::canReceive)
                .toList();
    }

    public boolean canReceive(UUID uuid) {
        Player player = plugin.getServer().getPlayer(uuid);

        return player != null && canReceive(player);
    }
}
