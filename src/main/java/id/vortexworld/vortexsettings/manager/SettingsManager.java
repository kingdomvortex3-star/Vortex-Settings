
package id.vortexworld.vortexsettings.manager;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SettingsManager {

    private final VortexSettings plugin;

    private final Map<UUID, Map<String, Boolean>> cache =
            new ConcurrentHashMap<>();

    public SettingsManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public void loadPlayer(Player player) {
        UUID uuid = player.getUniqueId();

        plugin.getPlayerRepository().createPlayer(uuid);

        Map<String, Boolean> settings =
                plugin.getPlayerRepository().getSettings(uuid);

        cache.put(uuid, new ConcurrentHashMap<>(settings));
    }

    public boolean getSetting(Player player, String setting) {
        Map<String, Boolean> settings =
                cache.get(player.getUniqueId());

        if (settings == null) {
            return true;
        }

        return settings.getOrDefault(setting, true);
    }

    public void setSetting(
            Player player,
            String setting,
            boolean value
    ) {
        UUID uuid = player.getUniqueId();

        Map<String, Boolean> settings =
                cache.computeIfAbsent(
                        uuid,
                        key -> new ConcurrentHashMap<>()
                );

        settings.put(setting, value);

        plugin.getPlayerRepository().updateSetting(
                uuid,
                setting,
                value
        );
    }

    public boolean toggleSetting(
            Player player,
            String setting
    ) {
        boolean newValue = !getSetting(player, setting);

        setSetting(player, setting, newValue);

        return newValue;
    }

    public void unloadPlayer(Player player) {
        cache.remove(player.getUniqueId());
    }

    public void clearCache() {
        cache.clear();
    }
}
