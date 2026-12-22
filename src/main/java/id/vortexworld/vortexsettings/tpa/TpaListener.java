
package id.vortexworld.vortexsettings.tpa;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class TpaListener implements Listener {

    private final TpaManager manager;

    public TpaListener(TpaManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.clearPlayer(event.getPlayer());
    }
}
