package dev.questcore.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.questcore.QuestCore;
import org.bukkit.Bukkit;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private HikariDataSource dataSource;
    private final QuestCore plugin;

    public DatabaseManager(QuestCore plugin) {
        this.plugin = plugin;
    }

    public void init() {
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        File dbFile = new File(dataFolder, "database.db");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setPoolName("QuestCore-SQLitePool");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(10000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        dataSource = new HikariDataSource(config);

        createTables();
    }

    private void createTables() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                
                // Table for Player Profiles (Streaks, stats, etc.)
                stmt.execute("CREATE TABLE IF NOT EXISTS player_data (" +
                        "uuid VARCHAR(36) PRIMARY KEY, " +
                        "current_streak INTEGER DEFAULT 0, " +
                        "longest_streak INTEGER DEFAULT 0, " +
                        "total_quests_completed INTEGER DEFAULT 0, " +
                        "last_reroll_time BIGINT DEFAULT 0" +
                        ")");
                
                try {
                    stmt.execute("ALTER TABLE player_data ADD COLUMN last_reroll_time BIGINT DEFAULT 0");
                } catch (SQLException ignore) {}

                // Table for Quest Progress
                stmt.execute("CREATE TABLE IF NOT EXISTS quest_progress (" +
                        "uuid VARCHAR(36), " +
                        "quest_id VARCHAR(100), " +
                        "progress INTEGER DEFAULT 0, " +
                        "completed BOOLEAN DEFAULT false, " +
                        "completion_time BIGINT, " +
                        "reward_claimed BOOLEAN DEFAULT false, " +
                        "PRIMARY KEY (uuid, quest_id)" +
                        ")");

                // Attempt to upgrade existing tables
                try {
                    stmt.execute("ALTER TABLE quest_progress ADD COLUMN reward_claimed BOOLEAN DEFAULT false");
                } catch (SQLException ignore) {
                    // Column already exists
                }

                // Table for Historical completed quests (Chronicle/HoF support)
                stmt.execute("CREATE TABLE IF NOT EXISTS quest_history (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "uuid VARCHAR(36), " +
                        "quest_id VARCHAR(100), " +
                        "completion_time BIGINT" +
                        ")");

                // Table for Global Quest Progress
                stmt.execute("CREATE TABLE IF NOT EXISTS global_progress (" +
                        "quest_id VARCHAR(100) PRIMARY KEY, " +
                        "progress INTEGER DEFAULT 0" +
                        ")");
                
                // Table for Player Claimed Global Quests
                stmt.execute("CREATE TABLE IF NOT EXISTS player_claimed_global (" +
                        "uuid VARCHAR(36), " +
                        "quest_id VARCHAR(100), " +
                        "PRIMARY KEY (uuid, quest_id)" +
                        ")");

                plugin.getLogger().info("Database tables verified successfully.");

            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to create database tables!");
                e.printStackTrace();
            }
        });
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
