package dev.questcore.integration;

import dev.questcore.QuestCore;
import dev.questcore.model.PlayerData;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderAPIHook extends PlaceholderExpansion {

    private final QuestCore plugin;
    private static boolean registered = false;

    public PlaceholderAPIHook(QuestCore plugin) {
        this.plugin = plugin;
    }

    public static void init(QuestCore plugin) {
        if (org.bukkit.Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderAPIHook(plugin).register();
            registered = true;
            plugin.getLogger().info("PlaceholderAPI hook registered!");
        }
    }

    public static boolean isHookRegistered() {
        return registered;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "questcore";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Antigravity";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";

        PlayerData data = plugin.getPlayerManager().getPlayerData(player.getUniqueId());
        if (data == null) return "0";

        if (params.equalsIgnoreCase("quests_completed")) {
            return String.valueOf(data.getTotalQuestsCompleted());
        }
        if (params.equalsIgnoreCase("current_streak")) {
            return String.valueOf(data.getCurrentStreak());
        }
        if (params.equalsIgnoreCase("longest_streak")) {
            return String.valueOf(data.getLongestStreak());
        }
        if (params.equalsIgnoreCase("active_daily")) {
            long active = data.getActiveQuests().values().stream()
                    .map(p -> plugin.getQuestManager().getQuest(p.getQuestId()))
                    .filter(q -> q != null && q.getCategory() == dev.questcore.model.QuestCategory.DAILY)
                    .count();
            return String.valueOf(active);
        }

        return null;
    }
}
