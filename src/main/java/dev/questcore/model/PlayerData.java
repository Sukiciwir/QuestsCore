package dev.questcore.model;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private int currentStreak;
    private int longestStreak;
    private int totalQuestsCompleted;
    private long lastRerollTime;
    private final Map<String, QuestProgress> activeQuests;
    private final java.util.Set<String> claimedGlobalQuests;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.currentStreak = 0;
        this.longestStreak = 0;
        this.totalQuestsCompleted = 0;
        this.lastRerollTime = 0;
        this.activeQuests = new HashMap<>();
        this.claimedGlobalQuests = new java.util.HashSet<>();
    }

    public UUID getUuid() {
        return uuid;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public int getTotalQuestsCompleted() {
        return totalQuestsCompleted;
    }

    public void setTotalQuestsCompleted(int totalQuestsCompleted) {
        this.totalQuestsCompleted = totalQuestsCompleted;
    }

    public void incrementTotalQuestsCompleted() {
        this.totalQuestsCompleted++;
    }

    public long getLastRerollTime() {
        return lastRerollTime;
    }

    public void setLastRerollTime(long lastRerollTime) {
        this.lastRerollTime = lastRerollTime;
    }

    public Map<String, QuestProgress> getActiveQuests() {
        return activeQuests;
    }
    
    public java.util.Set<String> getClaimedGlobalQuests() {
        return claimedGlobalQuests;
    }

    public QuestProgress getQuestProgress(String questId) {
        return activeQuests.get(questId);
    }

    public void addActiveQuest(QuestProgress progress) {
        activeQuests.put(progress.getQuestId(), progress);
    }

    public void removeActiveQuest(String questId) {
        activeQuests.remove(questId);
    }
}
