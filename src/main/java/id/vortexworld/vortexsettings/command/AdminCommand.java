
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class AdminCommand implements CommandExecutor {

    private final VortexSettings plugin;

    public AdminCommand(VortexSettings plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!sender.hasPermission("vortexsettings.admin")) {
            sender.sendMessage(color("&cKamu tidak memiliki izin."));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadConfig();
                plugin.getConfigManager().reloadAll();

                sender.sendMessage(
                        color("&aVortexSettings berhasil di-reload.")
                );
            }

            case "info" -> {
                sender.sendMessage(color("&8&m--------------------------"));
                sender.sendMessage(color("&5VortexSettings &7v1.0.0"));
                sender.sendMessage(color("&7Developer: &fVortex Teams"));
                sender.sendMessage(color("&7Database: &fSQLite"));
                sender.sendMessage(color("&7Online players: &f"
                        + plugin.getServer().getOnlinePlayers().size()));
                sender.sendMessage(color("&8&m--------------------------"));
            }

            default -> sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(color("&8&m--------------------------"));
        sender.sendMessage(color("&5VortexSettings &7Admin Commands"));
        sender.sendMessage(color("&d/vsettings reload &7- Reload configuration"));
        sender.sendMessage(color("&d/vsettings info &7- Plugin information"));
        sender.sendMessage(color("&8&m--------------------------"));
    }

    private String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes(
                '&',
                text
        );
    }
}
