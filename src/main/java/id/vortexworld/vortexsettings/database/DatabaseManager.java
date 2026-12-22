
package id.vortexworld.vortexsettings.database;

import id.vortexworld.vortexsettings.VortexSettings;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private final VortexSettings plugin;
    private Connection connection;

    public DatabaseManager(VortexSettings plugin) {
        this.plugin = plugin;
    }

    public boolean connect() {
        try {
            File folder = new File(plugin.getDataFolder(), "database");

            if (!folder.exists() && !folder.mkdirs()) {
                plugin.getLogger().severe(
                        "Could not create database folder."
                );
                return false;
            }

            File database = new File(folder, "vortexsettings.db");

            Class.forName("org.sqlite.JDBC");

            connection = DriverManager.getConnection(
                    "jdbc:sqlite:" + database.getAbsolutePath()
            );

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA journal_mode = WAL");
                statement.execute("PRAGMA busy_timeout = 5000");
            }

            return true;

        } catch (Exception exception) {
            plugin.getLogger().severe(
                    "Database error: " + exception.getMessage()
            );
            return false;
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException exception) {
            return false;
        }
    }

    public void close() {
        if (!isConnected()) {
            return;
        }

        try {
            connection.close();
        } catch (SQLException exception) {
            plugin.getLogger().severe(
                    "Could not close database: "
                            + exception.getMessage()
            );
        }
    }
}
