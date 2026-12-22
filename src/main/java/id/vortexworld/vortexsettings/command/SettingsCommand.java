
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.gui.GUIManager;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SettingsCommand implements CommandExecutor {

    private final GUIManager guiManager;

    public SettingsCommand(GUIManager guiManager) {
        this.guiManager = guiManager;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (!player.hasPermission("vortexsettings.player")) {
            player.sendMessage(
                    guiManager.color("&cKamu tidak memiliki izin.")
            );
            return true;
        }

        guiManager.openMain(player);
        return true;
    }
}
