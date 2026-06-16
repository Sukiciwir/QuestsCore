package dev.questcore.command;

import dev.questcore.QuestCore;
import dev.questcore.gui.QuestMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class QuestCommand implements CommandExecutor, org.bukkit.command.TabCompleter {

    private final QuestCore plugin;
    private final QuestMenu questMenu;

    public QuestCommand(QuestCore plugin) {
        this.plugin = plugin;
        this.questMenu = new QuestMenu(plugin);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        
        // Handle admin commands
        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("questcore.admin")) {
                    sender.sendMessage("§cYou do not have permission.");
                    return true;
                }
                plugin.getQuestManager().loadQuestsFromConfig();
                sender.sendMessage("§a[QuestCore] quests.yml has been reloaded!");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("reroll")) {
                if (!sender.hasPermission("questcore.admin")) {
                    sender.sendMessage("§cYou do not have permission.");
                    return true;
                }
                
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: /questcore reroll <player>");
                    return true;
                }
                
                Player target = org.bukkit.Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage("§cPlayer not found.");
                    return true;
                }
                
                dev.questcore.model.PlayerData data = plugin.getPlayerManager().getPlayerData(target.getUniqueId());
                if (data == null) {
                    sender.sendMessage("§cPlayer data not loaded yet.");
                    return true;
                }
                
                plugin.getQuestGenerator().rerollQuests(target, data);
                sender.sendMessage("§a[QuestCore] Rerolled quests for " + target.getName() + "!");
                target.sendMessage("§a[QuestCore] Your quests have been rerolled by an admin!");
                return true;
            }
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can open the GUI. Use /questcore reload or reroll from console.");
            return true;
        }

        Player player = (Player) sender;
        
        // Open the Main Menu GUI
        questMenu.openMainMenu(player);

        return true;
    }

    @Override
    public java.util.List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("questcore.admin")) {
            return java.util.Collections.emptyList();
        }
        
        if (args.length == 1) {
            java.util.List<String> completions = new java.util.ArrayList<>();
            if ("reload".startsWith(args[0].toLowerCase())) completions.add("reload");
            if ("reroll".startsWith(args[0].toLowerCase())) completions.add("reroll");
            return completions;
        } else if (args.length == 2 && args[0].equalsIgnoreCase("reroll")) {
            return null; // Return null to use default online players list
        }
        
        return java.util.Collections.emptyList();
    }
}
