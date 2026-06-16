package dev.questcore.generator;

import dev.questcore.QuestCore;
import dev.questcore.model.PlayerData;
import dev.questcore.model.Quest;
import dev.questcore.model.QuestCategory;
import dev.questcore.model.QuestProgress;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class QuestGenerator {
    private final QuestCore plugin;

    public QuestGenerator(QuestCore plugin) {
        this.plugin = plugin;
    }

    public void generateDailyQuests(Player player, PlayerData data) {
        List<Quest> dailyPool = plugin.getQuestManager().getQuestsByCategory(QuestCategory.DAILY).stream()
                .filter(q -> q.getPermission() == null || player.hasPermission(q.getPermission()))
                .collect(Collectors.toList());
        if (dailyPool.isEmpty()) return;

        // Seed based on Player UUID and current day
        java.util.Calendar cal = java.util.Calendar.getInstance();
        long seed = player.getUniqueId().hashCode() + (cal.get(java.util.Calendar.YEAR) * 1000L) + cal.get(java.util.Calendar.DAY_OF_YEAR);
        java.util.Random rand = new java.util.Random(seed);
        
        List<Quest> shuffled = new java.util.ArrayList<>(dailyPool);
        java.util.Collections.shuffle(shuffled, rand);
        
        int limit = Math.min(5, shuffled.size());
        for (int i = 0; i < limit; i++) {
            Quest quest = shuffled.get(i);
            if (data.getQuestProgress(quest.getId()) == null) {
                QuestProgress progress = new QuestProgress(quest.getId(), 0, false, 0, false);
                data.addActiveQuest(progress);
            }
        }
    }

    public void generateWeeklyQuests(Player player, PlayerData data) {
        List<Quest> weeklyPool = plugin.getQuestManager().getQuestsByCategory(QuestCategory.WEEKLY).stream()
                .filter(q -> q.getPermission() == null || player.hasPermission(q.getPermission()))
                .collect(Collectors.toList());
        if (weeklyPool.isEmpty()) return;

        // Seed based on current week (global)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        long seed = (cal.get(java.util.Calendar.YEAR) * 100L) + cal.get(java.util.Calendar.WEEK_OF_YEAR);
        java.util.Random rand = new java.util.Random(seed);
        
        List<Quest> shuffled = new java.util.ArrayList<>(weeklyPool);
        java.util.Collections.shuffle(shuffled, rand);
        
        int limit = Math.min(5, shuffled.size());
        for (int i = 0; i < limit; i++) {
            Quest quest = shuffled.get(i);
            if (data.getQuestProgress(quest.getId()) == null) {
                QuestProgress progress = new QuestProgress(quest.getId(), 0, false, 0, false);
                data.addActiveQuest(progress);
            }
        }
    }

    public void generateMonthlyQuests(Player player, PlayerData data) {
        List<Quest> monthlyPool = plugin.getQuestManager().getQuestsByCategory(QuestCategory.MONTHLY).stream()
                .filter(q -> q.getPermission() == null || player.hasPermission(q.getPermission()))
                .collect(Collectors.toList());
        if (monthlyPool.isEmpty()) return;

        // Seed based on current month (global)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        long seed = (cal.get(java.util.Calendar.YEAR) * 100L) + cal.get(java.util.Calendar.MONTH);
        java.util.Random rand = new java.util.Random(seed);
        
        List<Quest> shuffled = new java.util.ArrayList<>(monthlyPool);
        java.util.Collections.shuffle(shuffled, rand);
        
        int limit = Math.min(5, shuffled.size());
        for (int i = 0; i < limit; i++) {
            Quest quest = shuffled.get(i);
            if (data.getQuestProgress(quest.getId()) == null) {
                QuestProgress progress = new QuestProgress(quest.getId(), 0, false, 0, false);
                data.addActiveQuest(progress);
            }
        }
    }

    public void checkAndGenerateQuests(Player player) {
        PlayerData data = plugin.getPlayerManager().getPlayerData(player.getUniqueId());
        if (data == null) return;

        // TODO: We should properly handle "deleting" old active quests when the day/week/month rolls over.
        // For now, it simply assigns missing quests.

        long activeDailies = countActive(data, QuestCategory.DAILY);
        if (activeDailies == 0) generateDailyQuests(player, data);

        long activeWeeklies = countActive(data, QuestCategory.WEEKLY);
        if (activeWeeklies == 0) generateWeeklyQuests(player, data);
        
        long activeMonthlies = countActive(data, QuestCategory.MONTHLY);
        if (activeMonthlies == 0) generateMonthlyQuests(player, data);
    }
    
    private long countActive(PlayerData data, QuestCategory category) {
        return data.getActiveQuests().values().stream()
                .map(p -> plugin.getQuestManager().getQuest(p.getQuestId()))
                .filter(q -> q != null && q.getCategory() == category)
                .count();
    }

    public void rerollQuests(Player player, PlayerData data) {
        // Clear existing quests
        data.getActiveQuests().clear();

        // Generate completely random ones (no fixed seed)
        List<Quest> dailyPool = plugin.getQuestManager().getQuestsByCategory(QuestCategory.DAILY).stream()
                .filter(q -> q.getPermission() == null || player.hasPermission(q.getPermission()))
                .collect(Collectors.toList());
        List<Quest> weeklyPool = plugin.getQuestManager().getQuestsByCategory(QuestCategory.WEEKLY).stream()
                .filter(q -> q.getPermission() == null || player.hasPermission(q.getPermission()))
                .collect(Collectors.toList());
        List<Quest> monthlyPool = plugin.getQuestManager().getQuestsByCategory(QuestCategory.MONTHLY).stream()
                .filter(q -> q.getPermission() == null || player.hasPermission(q.getPermission()))
                .collect(Collectors.toList());

        java.util.Random rand = new java.util.Random(); // True random for rerolls

        if (!dailyPool.isEmpty()) {
            List<Quest> shuffled = new java.util.ArrayList<>(dailyPool);
            java.util.Collections.shuffle(shuffled, rand);
            for (int i = 0; i < Math.min(5, shuffled.size()); i++) {
                data.addActiveQuest(new QuestProgress(shuffled.get(i).getId(), 0, false, 0, false));
            }
        }

        if (!weeklyPool.isEmpty()) {
            List<Quest> shuffled = new java.util.ArrayList<>(weeklyPool);
            java.util.Collections.shuffle(shuffled, rand);
            for (int i = 0; i < Math.min(5, shuffled.size()); i++) {
                data.addActiveQuest(new QuestProgress(shuffled.get(i).getId(), 0, false, 0, false));
            }
        }

        if (!monthlyPool.isEmpty()) {
            List<Quest> shuffled = new java.util.ArrayList<>(monthlyPool);
            java.util.Collections.shuffle(shuffled, rand);
            for (int i = 0; i < Math.min(5, shuffled.size()); i++) {
                data.addActiveQuest(new QuestProgress(shuffled.get(i).getId(), 0, false, 0, false));
            }
        }

        plugin.getPlayerManager().savePlayerData(player.getUniqueId());
    }
}
