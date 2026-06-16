package dev.questcore.manager;

import dev.questcore.QuestCore;
import dev.questcore.model.Reward;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class RewardManager {
    private final QuestCore plugin;

    public RewardManager(QuestCore plugin) {
        this.plugin = plugin;
    }

    public void giveReward(Player player, Reward reward) {
        switch (reward.getCategory().toLowerCase()) {
            case "money":
                giveMoney(player, reward.getAmount());
                break;
            case "bp_xp":
                giveBattlePassXp(player, reward.getAmount());
                break;
            case "crate_key":
                giveCrateKey(player, reward);
                break;
            case "cosmetic":
                giveCosmetic(player, reward);
                break;
            case "title":
                giveTitle(player, reward);
                break;
            case "rarity_material":
                giveRarityMaterial(player, reward);
                break;
            case "world_token":
                giveWorldToken(player, reward.getAmount());
                break;
            default:
                plugin.getLogger().warning("Unknown reward category: " + reward.getCategory());
                break;
        }
    }

    private void giveMoney(Player player, double amount) {
        // TODO: Vault integration
        plugin.getLogger().info("Given " + amount + " money to " + player.getName());
    }

    private void giveBattlePassXp(Player player, double amount) {
        dev.questcore.integration.BattlePassHook.addXp(player, amount);
        plugin.getLogger().info("Given " + amount + " BP XP to " + player.getName() + " via command.");
    }

    private void giveCrateKey(Player player, Reward reward) {
        // TODO: Crate Key integration (CrazyCrates / ExcellentCrates)
    }

    private void giveCosmetic(Player player, Reward reward) {
        // TODO: Cosmetic integration
    }

    private void giveTitle(Player player, Reward reward) {
        // TODO: Title integration (WorldCore or similar)
    }

    private void giveRarityMaterial(Player player, Reward reward) {
        // TODO: RarityCore integration
    }

    private void giveWorldToken(Player player, double amount) {
        // TODO: WorldCore token integration
    }
}
