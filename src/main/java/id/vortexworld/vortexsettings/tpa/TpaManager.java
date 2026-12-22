
package id.vortexworld.vortexsettings.tpa;

import id.vortexworld.vortexsettings.VortexSettings;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TpaManager {

    private final VortexSettings plugin;

    private final Map<UUID, UUID> requests =
            new ConcurrentHashMap<>();

    private final Map<UUID, Long> expirations =
            new ConcurrentHashMap<>();

    public TpaManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public boolean canReceive(Player player) {
        return plugin.getSettingsManager().getSetting(
                player,
                "tpa_requests"
        );
    }

    public void request(Player sender, Player target) {
        if (sender.equals(target)) {
            sender.sendMessage(color("&cKamu tidak bisa mengirim TPA kepada diri sendiri."));
            return;
        }

        if (!canReceive(target)) {
            sender.sendMessage(color("&cPemain tersebut menonaktifkan TPA."));
            return;
        }

        if (requests.containsKey(target.getUniqueId())) {
            sender.sendMessage(color("&cPemain tersebut masih memiliki permintaan TPA."));
            return;
        }

        long timeout = Math.max(
                10,
                plugin.getConfig().getLong("tpa.expiration-seconds", 60)
        );

        UUID senderUUID = sender.getUniqueId();
        UUID targetUUID = target.getUniqueId();

        requests.put(targetUUID, senderUUID);
        expirations.put(
                targetUUID,
                System.currentTimeMillis() + timeout * 1000L
        );

        sender.sendMessage(color(
                "&aPermintaan TPA dikirim kepada &f"
                        + target.getName()
                        + "&a."
        ));

        target.sendMessage(color(
                "&e"
                        + sender.getName()
                        + " &7ingin teleport kepadamu."
        ));

        target.sendMessage(color(
                "&aGunakan &f/tpaccept &aatau &c/tpdeny"
                        + " &7dalam "
                        + timeout
                        + " detik."
        ));

        Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> {
                    UUID current = requests.get(targetUUID);

                    if (current != null && current.equals(senderUUID)) {
                        requests.remove(targetUUID);
                        expirations.remove(targetUUID);

                        Player onlineSender =
                                Bukkit.getPlayer(senderUUID);

                        Player onlineTarget =
                                Bukkit.getPlayer(targetUUID);

                        if (onlineSender != null) {
                            onlineSender.sendMessage(color(
                                    "&cPermintaan TPA kamu telah kedaluwarsa."
                            ));
                        }

                        if (onlineTarget != null) {
                            onlineTarget.sendMessage(color(
                                    "&cPermintaan TPA dari "
                                            + (onlineSender == null
                                            ? "pemain"
                                            : onlineSender.getName())
                                            + " telah kedaluwarsa."
                            ));
                        }
                    }
                },
                timeout * 20L
        );
    }

    public void accept(Player target) {
        UUID targetUUID = target.getUniqueId();
        UUID senderUUID = requests.remove(targetUUID);
        expirations.remove(targetUUID);

        if (senderUUID == null) {
            target.sendMessage(color("&cKamu tidak memiliki permintaan TPA."));
            return;
        }

        Player sender = Bukkit.getPlayer(senderUUID);

        if (sender == null) {
            target.sendMessage(color("&cPemain yang meminta TPA sudah offline."));
            return;
        }

        sender.teleportAsync(target.getLocation()).thenAccept(success ->
                Bukkit.getScheduler().runTask(plugin, () -> {
                    if (!sender.isOnline()) {
                        return;
                    }

                    if (success) {
                        sender.sendMessage(color(
                                "&aKamu berhasil teleport ke "
                                        + target.getName()
                                        + "."
                        ));

                        if (target.isOnline()) {
                            target.sendMessage(color(
                                    "&a"
                                            + sender.getName()
                                            + " berhasil teleport kepadamu."
                            ));
                        }
                    } else {
                        sender.sendMessage(color(
                                "&cTeleport gagal dilakukan."
                        ));
                    }
                })
        );
    }

    public void deny(Player target) {
        UUID targetUUID = target.getUniqueId();
        UUID senderUUID = requests.remove(targetUUID);
        expirations.remove(targetUUID);

        if (senderUUID == null) {
            target.sendMessage(color("&cKamu tidak memiliki permintaan TPA."));
            return;
        }

        Player sender = Bukkit.getPlayer(senderUUID);

        target.sendMessage(color("&cPermintaan TPA ditolak."));

        if (sender != null) {
            sender.sendMessage(color(
                    "&cPermintaan TPA kamu ditolak oleh "
                            + target.getName()
                            + "."
            ));
        }
    }

    public void clearPlayer(Player player) {
        UUID uuid = player.getUniqueId();

        requests.remove(uuid);
        expirations.remove(uuid);

        UUID requester = requests.entrySet().stream()
                .filter(entry -> entry.getValue().equals(uuid))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);

        if (requester != null) {
            requests.remove(requester);
            expirations.remove(requester);
        }
    }

    private String color(String text) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
    }
}
