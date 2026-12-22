
package id.vortexworld.vortexsettings.chat;

import io.papermc.paper.event.player.AsyncChatEvent;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.entity.Player;

public class ChatListener implements Listener {

    private final PublicChatManager chatManager;

    public ChatListener(PublicChatManager chatManager) {
        this.chatManager = chatManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        event.viewers().removeIf(audience -> {
            if (!(audience instanceof Player player)) {
                return false;
            }

            return !chatManager.canReceive(player);
        });
    }
}
