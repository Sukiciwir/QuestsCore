package dev.questcore.model;

import java.util.List;

public class Quest {
    private final String id;
    private final String name;
    private final List<String> description;
    private final QuestCategory category;
    private final QuestDifficulty difficulty;
    private final int requiredAmount;
    private final List<Reward> rewards;
    private final List<String> tags;
    private final String permission;

    public Quest(String id, String name, List<String> description, QuestCategory category, 
                 QuestDifficulty difficulty, int requiredAmount, List<Reward> rewards, List<String> tags, String permission) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.difficulty = difficulty;
        this.requiredAmount = requiredAmount;
        this.rewards = rewards;
        this.tags = tags;
        this.permission = permission;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getDescription() {
        return description;
    }

    public QuestCategory getCategory() {
        return category;
    }

    public QuestDifficulty getDifficulty() {
        return difficulty;
    }

    public int getRequiredAmount() {
        return requiredAmount;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getPermission() {
        return permission;
    }
}
