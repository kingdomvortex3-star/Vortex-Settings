
package id.vortexworld.vortexsettings.command;

import id.vortexworld.vortexsettings.VortexSettings;
import id.vortexworld.vortexsettings.chat.PrivateMessageManager;
import id.vortexworld.vortexsettings.gui.GUIManager;
import id.vortexworld.vortexsettings.tpa.TpaManager;

import org.bukkit.command.PluginCommand;

public class CommandManager {

    private final VortexSettings plugin;

    public CommandManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public void registerCommands(
            GUIManager guiManager,
            PrivateMessageManager privateMessageManager,
            TpaManager tpaManager
    ) {
        register("settings", new SettingsCommand(guiManager));
        register("vsettings", new AdminCommand(plugin));
        register("mobsetting", new MobCommand(plugin.getMobManager()));

        register("msg", new MessageCommand(privateMessageManager));
        register("reply", new ReplyCommand(privateMessageManager));

        register("tpa", new TpaCommand(tpaManager, "request"));
        register("tpaccept", new TpaCommand(tpaManager, "accept"));
        register("tpdeny", new TpaCommand(tpaManager, "deny"));
    }

    private void register(
            String name,
            org.bukkit.command.CommandExecutor executor
    ) {
        PluginCommand command = plugin.getCommand(name);

        if (command == null) {
            plugin.getLogger().warning(
                    "Command '" + name + "' is missing from plugin.yml."
            );
            return;
        }

        command.setExecutor(executor);
    }
}
