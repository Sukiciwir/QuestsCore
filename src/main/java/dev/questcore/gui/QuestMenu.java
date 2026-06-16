package dev.questcore.gui;

import dev.questcore.QuestCore;
import dev.questcore.model.PlayerData;
import dev.questcore.model.Quest;
import dev.questcore.model.QuestCategory;
import dev.questcore.model.QuestProgress;
import dev.questcore.model.Reward;
import dev.questcore.util.ProgressUtil;
import dev.questcore.util.MM;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import dev.triumphteam.gui.guis.PaginatedGui;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class QuestMenu {

    private final QuestCore plugin;

    public QuestMenu(QuestCore plugin) {
        this.plugin = plugin;
    }

    private GuiItem getFiller() {
        return ItemBuilder.from(Material.GRAY_STAINED_GLASS_PANE)
                .name(Component.empty())
                .asGuiItem(e -> e.setCancelled(true));
    }

    public void openMainMenu(Player player) {
        PlayerData data = plugin.getPlayerManager().getPlayerData(player.getUniqueId());
        if (data == null) {
            player.sendMessage(MM.INSTANCE.deserialize("<red>Failed to load your quest data. Please try again."));
            return;
        }

        Gui gui = Gui.gui()
                .title(MM.INSTANCE.deserialize("<gold><bold>QuestCore</bold> <dark_gray>| <gray>The Adventure Layer"))
                .rows(3)
                .create();

        gui.setDefaultClickAction(event -> event.setCancelled(true));
        gui.getFiller().fillBorder(getFiller());

        // Active Quests Item (Left Center)
        gui.setItem(2, 3, ItemBuilder.from(Material.WRITABLE_BOOK)
                .name(MM.INSTANCE.deserialize("<yellow><bold>Active Quests</bold>"))
                .lore(MM.INSTANCE.deserialize("<gray>Click to view your current progress."))
                .asGuiItem(event -> openActiveQuests(player, QuestCategory.DAILY)));

        // Statistics Item (Right Center)
        gui.setItem(2, 7, ItemBuilder.from(Material.PLAYER_HEAD)
                .name(MM.INSTANCE.deserialize("<aqua><bold>Your Statistics</bold>"))
                .lore(
                        MM.INSTANCE.deserialize("<gray>Quests Completed: <white>" + data.getTotalQuestsCompleted()),
                        MM.INSTANCE.deserialize("<gray>Current Streak: <white>" + data.getCurrentStreak() + " days"),
                        MM.INSTANCE.deserialize("<gray>Longest Streak: <white>" + data.getLongestStreak() + " days")
                )
                .asGuiItem(event -> event.setCancelled(true)));

        gui.open(player);
    }

    public void openActiveQuests(Player player, QuestCategory currentTab) {
        PlayerData data = plugin.getPlayerManager().getPlayerData(player.getUniqueId());
        if (data == null) return;

        String tabTitle = "<yellow><bold>Active Quests</bold>";
        if (currentTab == QuestCategory.DAILY) tabTitle = "<green><bold>Daily Quests</bold>";
        if (currentTab == QuestCategory.WEEKLY) tabTitle = "<aqua><bold>Weekly Quests</bold>";
        if (currentTab == QuestCategory.MONTHLY) tabTitle = "<light_purple><bold>Monthly Quests</bold>";

        PaginatedGui gui = Gui.paginated()
                .title(MM.INSTANCE.deserialize(tabTitle))
                .rows(6)
                .pageSize(28)
                .create();

        gui.setDefaultClickAction(event -> event.setCancelled(true));
        gui.getFiller().fillBorder(getFiller());

        // Tabs
        gui.setItem(1, 3, ItemBuilder.from(Material.IRON_INGOT).name(MM.INSTANCE.deserialize("<green><bold>Daily Quests</bold>")).asGuiItem(e -> {
            player.playSound(player.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 1f, 1f);
            openActiveQuests(player, QuestCategory.DAILY);
        }));
        gui.setItem(1, 5, ItemBuilder.from(Material.GOLD_INGOT).name(MM.INSTANCE.deserialize("<aqua><bold>Weekly Quests</bold>")).asGuiItem(e -> {
            player.playSound(player.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 1f, 1f);
            openActiveQuests(player, QuestCategory.WEEKLY);
        }));
        gui.setItem(1, 7, ItemBuilder.from(Material.DIAMOND).name(MM.INSTANCE.deserialize("<light_purple><bold>Monthly Quests</bold>")).asGuiItem(e -> {
            player.playSound(player.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 1f, 1f);
            openActiveQuests(player, QuestCategory.MONTHLY);
        }));

        List<QuestProgress> sortedProgress = new ArrayList<>(data.getActiveQuests().values());
        sortedProgress.sort(Comparator.comparingInt(p -> {
            Quest q = plugin.getQuestManager().getQuest(p.getQuestId());
            if (q == null) return 99;
            return q.getDifficulty().ordinal(); // Sort by difficulty inside the tab
        }));

        for (QuestProgress progress : sortedProgress) {
            Quest quest = plugin.getQuestManager().getQuest(progress.getQuestId());
            if (quest == null || quest.getCategory() != currentTab) continue;

            String status;
            if (progress.isCompleted()) {
                if (progress.isRewardClaimed()) {
                    status = "<green><bold>CLAIMED</bold>";
                } else {
                    status = "<gold><bold>CLICK TO CLAIM REWARD!</bold>";
                }
            } else {
                status = "<yellow>IN PROGRESS";
            }

            String progressBar = "<green>" + ProgressUtil.getProgressBar(progress.getCurrentProgress(), quest.getRequiredAmount());
            String percent = "<white>" + ProgressUtil.getPercentage(progress.getCurrentProgress(), quest.getRequiredAmount());

            List<Component> lore = new ArrayList<>();
            
            // Differentiator for category
            String catColor = "<gray>";
            switch (quest.getCategory()) {
                case DAILY: catColor = "<green>"; break;
                case WEEKLY: catColor = "<aqua>"; break;
                case MONTHLY: catColor = "<light_purple>"; break;
                default: break;
            }
            lore.add(MM.INSTANCE.deserialize(catColor + "<bold>" + quest.getCategory().name() + "</bold> <dark_gray>• " + quest.getDifficulty().getStars()));
            lore.add(Component.empty());
            
            for (String desc : quest.getDescription()) {
                lore.add(MM.INSTANCE.deserialize("<gray>" + desc));
            }

            lore.add(Component.empty());
            lore.add(MM.INSTANCE.deserialize("<gray>Rewards:"));
            for (Reward reward : quest.getRewards()) {
                lore.add(MM.INSTANCE.deserialize("<gray> • <yellow>" + reward.getAmount() + "x <white>" + reward.getCategory()));
            }

            lore.add(Component.empty());
            lore.add(MM.INSTANCE.deserialize("<gray>Progress: " + progressBar + " " + percent));
            lore.add(MM.INSTANCE.deserialize("<gray>(" + progress.getCurrentProgress() + "/" + quest.getRequiredAmount() + ")"));
            lore.add(Component.empty());
            lore.add(MM.INSTANCE.deserialize(status));

            Material mat = Material.PAPER;
            if (quest.getCategory() == QuestCategory.WEEKLY) mat = Material.BOOK;
            if (quest.getCategory() == QuestCategory.MONTHLY) mat = Material.KNOWLEDGE_BOOK;
            
            if (progress.isCompleted() && !progress.isRewardClaimed()) mat = Material.ENCHANTED_BOOK;
            if (progress.isRewardClaimed()) mat = Material.MINECART; // Just to show it's done and tucked away

            gui.addItem(ItemBuilder.from(mat)
                    .name(MM.INSTANCE.deserialize("<gold>" + quest.getName()))
                    .lore(lore)
                    .asGuiItem(event -> {
                        if (progress.isCompleted() && !progress.isRewardClaimed()) {
                            quest.getRewards().forEach(r -> plugin.getRewardManager().giveReward(player, r));
                            progress.setRewardClaimed(true);
                            plugin.getPlayerManager().savePlayerData(player.getUniqueId());
                            openActiveQuests(player, currentTab); // refresh
                        }
                    }));
        }

        // Pagination controls at the bottom
        gui.setItem(6, 3, ItemBuilder.from(Material.ARROW).name(MM.INSTANCE.deserialize("<green>Previous Page")).asGuiItem(e -> gui.previous()));
        gui.setItem(6, 7, ItemBuilder.from(Material.ARROW).name(MM.INSTANCE.deserialize("<green>Next Page")).asGuiItem(e -> gui.next()));
        gui.setItem(6, 5, ItemBuilder.from(Material.BARRIER).name(MM.INSTANCE.deserialize("<red>Back")).asGuiItem(e -> openMainMenu(player)));

        // Reroll Button (Bottom Right Corner)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        long currentDay = cal.get(java.util.Calendar.YEAR) * 1000L + cal.get(java.util.Calendar.DAY_OF_YEAR);
        boolean canReroll = data.getLastRerollTime() != currentDay;

        Material rerollMat = canReroll ? Material.ENDER_PEARL : Material.ENDER_EYE;
        String rerollName = canReroll ? "<light_purple><bold>Reroll All Quests</bold>" : "<red><bold>Reroll on Cooldown</bold>";
        String rerollLore = canReroll ? "<gray>Click to reroll your quests for free!\n<dark_gray>(1x per day limit)" : "<gray>You have already rerolled today!";

        gui.setItem(6, 9, ItemBuilder.from(rerollMat)
                .name(MM.INSTANCE.deserialize(rerollName))
                .lore(MM.INSTANCE.deserialize(rerollLore))
                .asGuiItem(e -> {
                    if (canReroll) {
                        data.setLastRerollTime(currentDay);
                        plugin.getQuestGenerator().rerollQuests(player, data);
                        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                        openActiveQuests(player, currentTab);
                    } else {
                        player.sendMessage(MM.INSTANCE.deserialize("<red>You have already used your free reroll today!"));
                        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    }
                }));

        gui.open(player);
    }
}
