
package id.vortexworld.vortexsettings.mobs;

import java.util.UUID;

public class MobSettings {

    private final UUID playerUUID;
    private boolean enabled;

    public MobSettings(UUID playerUUID, boolean enabled) {
        this.playerUUID = playerUUID;
        this.enabled = enabled;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }
}
