
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.chat.PrivateMessageManager;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class MessageCommand implements CommandExecutor {

    private final PrivateMessageManager manager;

    public MessageCommand(PrivateMessageManager manager) {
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

        if (args.length < 2) {
            player.sendMessage(color("&cGunakan: /msg <pemain> <pesan>"));
            return true;
        }

        Player target = player.getServer().getPlayerExact(args[0]);

        if (target == null) {
            player.sendMessage(color("&cPemain tidak ditemukan atau offline."));
            return true;
        }

        String message = String.join(
                " ",
                Arrays.copyOfRange(args, 1, args.length)
        );

        manager.send(player, target, message);
        return true;
    }

    private String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
    }
}
