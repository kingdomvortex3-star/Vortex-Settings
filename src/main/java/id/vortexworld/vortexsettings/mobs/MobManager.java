
package id.vortexworld.vortexsettings.mobs;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MobManager {

    private final VortexSettings plugin;

    private final Map<UUID, MobSettings> settings =
            new ConcurrentHashMap<>();

    public MobManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public boolean isDisabled(Player player) {
        return plugin.getSettingsManager()
                .getSetting(player, "mobs_disabled");
    }

    public void setDisabled(Player player, boolean disabled) {
        plugin.getSettingsManager().setSetting(
                player,
                "mobs_disabled",
                disabled
        );

        settings.put(
                player.getUniqueId(),
                new MobSettings(player.getUniqueId(), disabled)
        );
    }

    public boolean toggle(Player player) {
        boolean disabled = !isDisabled(player);

        setDisabled(player, disabled);

        return disabled;
    }

    public boolean isPlayerNearby(
            Player target,
            Player source,
            double radius
    ) {
        if (!target.getWorld().equals(source.getWorld())) {
            return false;
        }

        return target.getLocation().distanceSquared(
                source.getLocation()
        ) <= radius * radius;
    }

    public boolean shouldBlockMobSpawn(
            org.bukkit.Location location
    ) {
        if (location.getWorld() == null) {
            return false;
        }

        double radius = plugin.getConfig().getDouble(
                "mob-settings.radius",
                32.0
        );

        for (Player player : location.getWorld().getPlayers()) {
            if (!isDisabled(player)) {
                continue;
            }

            if (player.getLocation().distanceSquared(location)
                    <= radius * radius) {
                return true;
            }
        }

        return false;
    }
}
