
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.mobs.MobManager;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MobCommand implements CommandExecutor {

    private final MobManager mobManager;

    public MobCommand(MobManager mobManager) {
        this.mobManager = mobManager;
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
            player.sendMessage(color("&cKamu tidak memiliki izin."));
            return true;
        }

        boolean disabled = mobManager.toggle(player);

        if (disabled) {
            player.sendMessage(color(
                    "&aMob Disabled aktif. Spawn mob dibatasi dalam radius "
                            + mobManager.getRadius()
                            + " blok di sekitarmu."
            ));
        } else {
            player.sendMessage(color(
                    "&cMob Disabled dinonaktifkan."
            ));
        }

        return true;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
