
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.chat.PrivateMessageManager;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ReplyCommand implements CommandExecutor {

    private final PrivateMessageManager manager;

    public ReplyCommand(PrivateMessageManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(color("&cGunakan: /reply <pesan>"));
            return true;
        }

        Player target = manager.getReplyTarget(player);

        if (target == null) {
            player.sendMessage(color("&cTidak ada pemain untuk dibalas."));
            return true;
        }

        manager.send(player, target, String.join(" ", args));
        return true;
    }

    private String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
    }
}
