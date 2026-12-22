
package id.vortexworld.vortexsettings.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class SettingsMenuHolder implements InventoryHolder {

    private final String menu;

    public SettingsMenuHolder(String menu) {
        this.menu = menu;
    }

    public String getMenu() {
        return menu;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
