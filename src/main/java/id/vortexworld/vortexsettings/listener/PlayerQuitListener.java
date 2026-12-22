
package id.vortexworld.vortexsettings.listener;

import id.vortexworld.vortexsettings.manager.SettingsManager;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final SettingsManager settingsManager;

    public PlayerQuitListener(SettingsManager settingsManager) {
        this.settingsManager = settingsManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        settingsManager.unloadPlayer(event.getPlayer());
    }
}
