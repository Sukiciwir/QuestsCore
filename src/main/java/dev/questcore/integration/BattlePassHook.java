package dev.questcore.integration;

import org.bukkit.entity.Player;

public class BattlePassHook {

    public static void init() {
        // No init needed, we use commands now
    }

    public static void addXp(Player player, double amount) {
        org.bukkit.Bukkit.dispatchCommand(org.bukkit.Bukkit.getConsoleSender(), "battlepassadmin give xp " + player.getName() + " " + amount);
    }
}
