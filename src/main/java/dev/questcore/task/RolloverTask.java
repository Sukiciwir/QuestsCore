package dev.questcore.task;

import dev.questcore.QuestCore;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Calendar;

public class RolloverTask extends BukkitRunnable {

    private final QuestCore plugin;
    private int lastDay;

    public RolloverTask(QuestCore plugin) {
        this.plugin = plugin;
        this.lastDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
    }

    @Override
    public void run() {
        int currentDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        
        if (currentDay != lastDay) {
            lastDay = currentDay;
            plugin.getLogger().info("A new day has started! Generating new daily quests for online players...");
            
            for (Player player : Bukkit.getOnlinePlayers()) {
                dev.questcore.model.PlayerData data = plugin.getPlayerManager().getPlayerData(player.getUniqueId());
                if (data == null) continue;

                // Clear old active dailies
                data.getActiveQuests().entrySet().removeIf(entry -> {
                    dev.questcore.model.Quest q = plugin.getQuestManager().getQuest(entry.getValue().getQuestId());
                    return q != null && q.getCategory() == dev.questcore.model.QuestCategory.DAILY;
                });

                // Clear weekly if new week (simple heuristic: Monday rollover)
                // Clear monthly if new month

                plugin.getQuestGenerator().checkAndGenerateQuests(player);
                plugin.getPlayerManager().savePlayerData(player.getUniqueId());
                
                player.sendMessage("§a[QuestCore] A new day has begun! Your daily quests have been refreshed.");
            }
        }
    }
}
