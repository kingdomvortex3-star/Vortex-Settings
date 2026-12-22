
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.tpa.TpaManager;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpaCommand implements CommandExecutor {

    private final TpaManager manager;
    private final String action;

    public TpaCommand(TpaManager manager, String action) {
        this.manager = manager;
        this.action = action;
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

        switch (action) {
            case "request" -> {
                if (args.length != 1) {
                    player.sendMessage(color("&cGunakan: /tpa <pemain>"));
                    return true;
                }

                Player target = player.getServer().getPlayerExact(args[0]);

                if (target == null) {
                    player.sendMessage(color("&cPemain tidak ditemukan atau offline."));
                    return true;
                }

                manager.request(player, target);
            }

            case "accept" -> manager.accept(player);

            case "deny" -> manager.deny(player);

            default -> player.sendMessage(color("&cPerintah tidak dikenal."));
        }

        return true;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
