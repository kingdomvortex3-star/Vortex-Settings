
package id.vortexworld.vortexsettings.mobs;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class MobManager {

    private final VortexSettings plugin;

    public MobManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public boolean isDisabled(Player player) {
        return plugin.getSettingsManager().getSetting(
                player,
                "mobs_disabled"
        );
    }

    public void setDisabled(Player player, boolean disabled) {
        plugin.getSettingsManager().setSetting(
                player,
                "mobs_disabled",
                disabled
        );
    }

    public boolean toggle(Player player) {
        return plugin.getSettingsManager().toggleSetting(
                player,
                "mobs_disabled"
        );
    }

    public int getRadius() {
        return Math.max(
                0,
                plugin.getConfig().getInt("mob-settings.radius", 32)
        );
    }

    public boolean shouldBlockMobSpawn(Location location) {
        if (!plugin.getConfig().getBoolean("mob-settings.enabled", true)) {
            return false;
        }

        World world = location.getWorld();

        if (world == null) {
            return false;
        }

        if (!plugin.getConfig().getStringList("mob-settings.worlds")
                .contains(world.getName())) {
            return false;
        }

        double radiusSquared = getRadius() * (double) getRadius();

        for (Player player : world.getPlayers()) {
            if (!isDisabled(player)) {
                continue;
            }

            if (player.getLocation().distanceSquared(location)
                    <= radiusSquared) {
                return true;
            }
        }

        return false;
    }
}
