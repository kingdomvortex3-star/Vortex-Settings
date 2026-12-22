
package id.vortexworld.vortexsettings.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerRepository {

    private final DatabaseManager database;

    public PlayerRepository(DatabaseManager database) {
        this.database = database;
    }

    public void createTables() {
        String sql = """
                CREATE TABLE IF NOT EXISTS player_settings (
                    uuid TEXT PRIMARY KEY,
                    public_chat INTEGER NOT NULL DEFAULT 1,
                    private_messages INTEGER NOT NULL DEFAULT 1,
                    tpa_requests INTEGER NOT NULL DEFAULT 1,
                    mobs_disabled INTEGER NOT NULL DEFAULT 0,
                    notifications INTEGER NOT NULL DEFAULT 1,
                    scoreboard INTEGER NOT NULL DEFAULT 1,
                    sounds INTEGER NOT NULL DEFAULT 1,
                    auction_notifications INTEGER NOT NULL DEFAULT 1,
                    payment_notifications INTEGER NOT NULL DEFAULT 1,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """;

        String homes = """
                CREATE TABLE IF NOT EXISTS player_homes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    uuid TEXT NOT NULL,
                    home_name TEXT NOT NULL,
                    world TEXT NOT NULL,
                    x DOUBLE NOT NULL,
                    y DOUBLE NOT NULL,
                    z DOUBLE NOT NULL,
                    yaw FLOAT NOT NULL,
                    pitch FLOAT NOT NULL,
                    UNIQUE(uuid, home_name)
                )
                """;

        String teams = """
                CREATE TABLE IF NOT EXISTS teams (
                    team_id TEXT PRIMARY KEY,
                    team_name TEXT NOT NULL UNIQUE,
                    leader_uuid TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
                """;

        String members = """
                CREATE TABLE IF NOT EXISTS team_members (
                    team_id TEXT NOT NULL,
                    player_uuid TEXT NOT NULL,
                    role TEXT NOT NULL DEFAULT 'MEMBER',
                    joined_at INTEGER NOT NULL,
                    PRIMARY KEY(team_id, player_uuid),
                    FOREIGN KEY(team_id) REFERENCES teams(team_id)
                        ON DELETE CASCADE
                )
                """;

        String invitations = """
                CREATE TABLE IF NOT EXISTS team_invitations (
                    team_id TEXT NOT NULL,
                    player_uuid TEXT NOT NULL,
                    invited_at INTEGER NOT NULL,
                    PRIMARY KEY(team_id, player_uuid),
                    FOREIGN KEY(team_id) REFERENCES teams(team_id)
                        ON DELETE CASCADE
                )
                """;

        String balances = """
                CREATE TABLE IF NOT EXISTS baltop_cache (
                    player_uuid TEXT PRIMARY KEY,
                    balance DOUBLE NOT NULL DEFAULT 0,
                    updated_at INTEGER NOT NULL
                )
                """;

        try (Connection connection = database.getConnection();
             var statement = connection.createStatement()) {

            statement.executeUpdate(sql);
            statement.executeUpdate(homes);
            statement.executeUpdate(teams);
            statement.executeUpdate(members);
            statement.executeUpdate(invitations);
            statement.executeUpdate(balances);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not create database tables.",
                    exception
            );
        }
    }

    public void createPlayer(UUID uuid) {
        String sql = """
                INSERT OR IGNORE INTO player_settings
                (uuid, created_at, updated_at)
                VALUES (?, ?, ?)
                """;

        long now = System.currentTimeMillis();

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, uuid.toString());
            statement.setLong(2, now);
            statement.setLong(3, now);
            statement.executeUpdate();

        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    public Map<String, Boolean> getSettings(UUID uuid) {
        Map<String, Boolean> settings = new HashMap<>();

        String sql = """
                SELECT * FROM player_settings WHERE uuid = ?
                """;

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setString(1, uuid.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    settings.put("public_chat",
                            result.getBoolean("public_chat"));
                    settings.put("private_messages",
                            result.getBoolean("private_messages"));
                    settings.put("tpa_requests",
                            result.getBoolean("tpa_requests"));
                    settings.put("mobs_disabled",
                            result.getBoolean("mobs_disabled"));
                    settings.put("notifications",
                            result.getBoolean("notifications"));
                    settings.put("scoreboard",
                            result.getBoolean("scoreboard"));
                    settings.put("sounds",
                            result.getBoolean("sounds"));
                    settings.put("auction_notifications",
                            result.getBoolean("auction_notifications"));
                    settings.put("payment_notifications",
                            result.getBoolean("payment_notifications"));
                }
            }

        } catch (SQLException exception) {
            exception.printStackTrace();
        }

        return settings;
    }

    public void updateSetting(UUID uuid, String setting, boolean value) {
        String[] allowed = {
                "public_chat",
                "private_messages",
                "tpa_requests",
                "mobs_disabled",
                "notifications",
                "scoreboard",
                "sounds",
                "auction_notifications",
                "payment_notifications"
        };

        boolean valid = false;

        for (String key : allowed) {
            if (key.equals(setting)) {
                valid = true;
                break;
            }
        }

        if (!valid) {
            throw new IllegalArgumentException(
                    "Invalid setting: " + setting
            );
        }

        String sql = """
                UPDATE player_settings
                SET %s = ?, updated_at = ?
                WHERE uuid = ?
                """.formatted(setting);

        try (PreparedStatement statement =
                     database.getConnection().prepareStatement(sql)) {

            statement.setBoolean(1, value);
            statement.setLong(2, System.currentTimeMillis());
            statement.setString(3, uuid.toString());
            statement.executeUpdate();

        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }
}
