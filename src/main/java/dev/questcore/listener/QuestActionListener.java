package dev.questcore.listener;

import dev.questcore.QuestCore;
import dev.questcore.model.PlayerData;
import dev.questcore.model.Quest;
import dev.questcore.model.QuestProgress;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.Map;

public class QuestActionListener implements Listener {
    private final QuestCore plugin;

    public QuestActionListener(QuestCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        String blockName = event.getBlock().getType().name();
        
        processAction(player, "MINE", blockName, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() != null) {
            Player player = event.getEntity().getKiller();
            String entityName = event.getEntity().getType().name();
            
            processAction(player, "KILL", entityName, 1);
        }
    }

    private void processAction(Player triggerPlayer, String actionType, String target, int baseAmount) {
        // Calculate amount with WorldCore modifiers
        double multiplier = dev.questcore.integration.WorldCoreHook.getMultiplier(actionType);
        int finalAmount = (int) Math.round(baseAmount * multiplier);
        if (finalAmount < 1) finalAmount = 1;

        // Share progress with party if enabled
        java.util.List<Player> partyMembers = dev.questcore.integration.PartiesHook.getOnlinePartyMembers(triggerPlayer);
        
        for (Player member : partyMembers) {
            applyProgressToPlayer(member, actionType, target, finalAmount);
        }
    }

    private void applyProgressToPlayer(Player player, String actionType, String target, int amount) {
        PlayerData data = plugin.getPlayerManager().getPlayerData(player.getUniqueId());
        if (data == null) return;

        boolean updated = false;

        for (Map.Entry<String, QuestProgress> entry : data.getActiveQuests().entrySet()) {
            QuestProgress progress = entry.getValue();
            if (progress.isCompleted()) continue;

            Quest quest = plugin.getQuestManager().getQuest(entry.getKey());
            if (quest == null) continue;

            // Example check: quest tags format "MINE:STONE" or "KILL:ZOMBIE"
            if (quest.getTags().contains(actionType + ":" + target) || quest.getTags().contains(actionType + ":ANY")) {
                progress.addProgress(amount);
                updated = true;

                if (progress.getCurrentProgress() >= quest.getRequiredAmount()) {
                    progress.setCompleted(true);
                    progress.setCompletionTime(System.currentTimeMillis());
                    data.incrementTotalQuestsCompleted();
                    // No auto reward anymore, players must claim it in GUI.
                    
                    player.sendMessage("§a[QuestCore] You have completed the quest: " + quest.getName() + "! §eType /quests to claim your reward.");
                    player.showTitle(net.kyori.adventure.title.Title.title(
                        dev.questcore.util.MM.INSTANCE.deserialize("<gold>Quest Completed!"),
                        dev.questcore.util.MM.INSTANCE.deserialize("<yellow>" + quest.getName())
                    ));
                    
                    // Particles and Sound
                    player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    player.spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);

                    // Streak Logic
                    long currentDay = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) + (java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) * 1000L);
                    // Basic streak handling (for robust streaks we'd track last_completed_day)
                    // We will just do a simple milestone check here for demonstration, assuming the streak increments when first daily is completed.
                    if (quest.getCategory() == dev.questcore.model.QuestCategory.DAILY) {
                        data.setCurrentStreak(data.getCurrentStreak() + 1);
                        if (data.getCurrentStreak() > data.getLongestStreak()) {
                            data.setLongestStreak(data.getCurrentStreak());
                        }
                        
                        // Check Milestones from Config
                        org.bukkit.configuration.ConfigurationSection ms = plugin.getConfig().getConfigurationSection("streak_milestones." + data.getCurrentStreak());
                        if (ms != null || plugin.getConfig().contains("streak_milestones." + data.getCurrentStreak())) {
                            java.util.List<String> rewards = plugin.getConfig().getStringList("streak_milestones." + data.getCurrentStreak());
                            for (String rStr : rewards) {
                                dev.questcore.model.Reward r = dev.questcore.model.Reward.fromString(rStr);
                                plugin.getRewardManager().giveReward(player, r);
                            }
                            player.sendMessage(dev.questcore.util.MM.INSTANCE.deserialize("<gold><bold>STREAK MILESTONE ACHIEVED: " + data.getCurrentStreak() + " DAYS!</bold>"));
                        }
                    }

                    if (quest.getDifficulty() == dev.questcore.model.QuestDifficulty.LEGENDARY) {
                        dev.questcore.integration.DiscoveryCoreHook.triggerDiscovery(player, "FIRST_LEGENDARY_QUEST");
                    }
                }
            }
        }

        if (updated) {
            // Save async if progress made
            plugin.getPlayerManager().savePlayerData(player.getUniqueId());
        }
    }
}
