package dev.questcore.manager;

import dev.questcore.QuestCore;
import dev.questcore.model.PlayerData;
import dev.questcore.model.QuestProgress;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerManager {
    private final QuestCore plugin;
    private final Map<UUID, PlayerData> playerCache;

    public PlayerManager(QuestCore plugin) {
        this.plugin = plugin;
        this.playerCache = new ConcurrentHashMap<>();
    }

    public PlayerData getPlayerData(UUID uuid) {
        return playerCache.get(uuid);
    }

    public java.util.concurrent.CompletableFuture<PlayerData> loadPlayerData(UUID uuid) {
        java.util.concurrent.CompletableFuture<PlayerData> future = new java.util.concurrent.CompletableFuture<>();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            PlayerData data = new PlayerData(uuid);
            
            try (Connection conn = plugin.getDatabaseManager().getConnection()) {
                // Load core stats
                try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM player_data WHERE uuid = ?")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            data.setCurrentStreak(rs.getInt("current_streak"));
                            data.setLongestStreak(rs.getInt("longest_streak"));
                            data.setTotalQuestsCompleted(rs.getInt("total_quests_completed"));
                            try {
                                data.setLastRerollTime(rs.getLong("last_reroll_time"));
                            } catch (SQLException ignore) {}
                        } else {
                            // Insert new
                            try (PreparedStatement insert = conn.prepareStatement("INSERT INTO player_data (uuid) VALUES (?)")) {
                                insert.setString(1, uuid.toString());
                                insert.executeUpdate();
                            }
                        }
                    }
                }

                // Load active quests
                try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM quest_progress WHERE uuid = ? AND completed = false")) {
                    ps.setString(1, uuid.toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String questId = rs.getString("quest_id");
                            int progress = rs.getInt("progress");
                            boolean completed = rs.getBoolean("completed");
                            long completionTime = rs.getLong("completion_time");
                            boolean rewardClaimed = false;
                            try {
                                rewardClaimed = rs.getBoolean("reward_claimed");
                            } catch (SQLException ignore) {}
                            
                            data.addActiveQuest(new QuestProgress(questId, progress, completed, completionTime, rewardClaimed));
                        }
                    }
                }
                
                // Load claimed global quests
                try (PreparedStatement cgStmt = conn.prepareStatement("SELECT quest_id FROM player_claimed_global WHERE uuid = ?")) {
                    cgStmt.setString(1, uuid.toString());
                    try (ResultSet cgRs = cgStmt.executeQuery()) {
                        while (cgRs.next()) {
                            data.getClaimedGlobalQuests().add(cgRs.getString("quest_id"));
                        }
                    }
                }
                
                playerCache.put(uuid, data);
                future.complete(data);
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to load player data for " + uuid);
                e.printStackTrace();
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    public void savePlayerData(UUID uuid) {
        PlayerData data = playerCache.get(uuid);
        if (data == null) return;

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try (Connection conn = plugin.getDatabaseManager().getConnection()) {
                // Update stats
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE player_data SET current_streak = ?, longest_streak = ?, total_quests_completed = ?, last_reroll_time = ? WHERE uuid = ?")) {
                    ps.setInt(1, data.getCurrentStreak());
                    ps.setInt(2, data.getLongestStreak());
                    ps.setInt(3, data.getTotalQuestsCompleted());
                    ps.setLong(4, data.getLastRerollTime());
                    ps.setString(5, uuid.toString());
                    ps.executeUpdate();
                }

                // Update active quests
                for (QuestProgress progress : data.getActiveQuests().values()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT OR REPLACE INTO quest_progress (uuid, quest_id, progress, completed, completion_time, reward_claimed) VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, uuid.toString());
                        ps.setString(2, progress.getQuestId());
                        ps.setInt(3, progress.getCurrentProgress());
                        ps.setBoolean(4, progress.isCompleted());
                        ps.setLong(5, progress.getCompletionTime());
                        ps.setBoolean(6, progress.isRewardClaimed());
                        ps.executeUpdate();
                    }
                }

                // Save claimed global quests
                try (PreparedStatement delCg = conn.prepareStatement("DELETE FROM player_claimed_global WHERE uuid = ?")) {
                    delCg.setString(1, uuid.toString());
                    delCg.executeUpdate();
                }
                if (!data.getClaimedGlobalQuests().isEmpty()) {
                    try (PreparedStatement insCg = conn.prepareStatement("INSERT INTO player_claimed_global (uuid, quest_id) VALUES (?, ?)")) {
                        for (String qId : data.getClaimedGlobalQuests()) {
                            insCg.setString(1, uuid.toString());
                            insCg.setString(2, qId);
                            insCg.addBatch();
                        }
                        insCg.executeBatch();
                    }
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to save player data for " + uuid);
                e.printStackTrace();
            }
        });
    }

    public void unloadPlayerData(UUID uuid) {
        savePlayerData(uuid);
        playerCache.remove(uuid);
    }
}
