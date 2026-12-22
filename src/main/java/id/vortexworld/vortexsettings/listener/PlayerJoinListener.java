
package id.vortexworld.vortexsettings.listener;

import id.vortexworld.vortexsettings.manager.SettingsManager;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final SettingsManager settingsManager;

    public PlayerJoinListener(SettingsManager settingsManager) {
        this.settingsManager = settingsManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        settingsManager.loadPlayer(event.getPlayer());
    }
}
