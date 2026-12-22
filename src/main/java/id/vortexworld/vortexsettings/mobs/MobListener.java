
package id.vortexworld.vortexsettings.mobs;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class MobListener implements Listener {

    private final MobManager mobManager;

    public MobListener(MobManager mobManager) {
        this.mobManager = mobManager;
    }

    @EventHandler
    public void onMobSpawn(CreatureSpawnEvent event) {
        if (mobManager.shouldBlockMobSpawn(
                event.getLocation()
        )) {
            event.setCancelled(true);
        }
    }
}
