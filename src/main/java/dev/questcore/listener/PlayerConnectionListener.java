package dev.questcore.listener;

import dev.questcore.QuestCore;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener {
    private final QuestCore plugin;

    public PlayerConnectionListener(QuestCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Load player data asynchronously and then generate quests on main thread
        plugin.getPlayerManager().loadPlayerData(event.getPlayer().getUniqueId()).thenAccept(data -> {
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                plugin.getQuestGenerator().checkAndGenerateQuests(event.getPlayer());
            });
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Save and unload data
        plugin.getPlayerManager().unloadPlayerData(event.getPlayer().getUniqueId());
    }
}
