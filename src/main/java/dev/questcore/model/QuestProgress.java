package dev.questcore.model;

public class QuestProgress {
    private final String questId;
    private int currentProgress;
    private boolean completed;
    private long completionTime;
    private boolean rewardClaimed;

    public QuestProgress(String questId, int currentProgress, boolean completed, long completionTime, boolean rewardClaimed) {
        this.questId = questId;
        this.currentProgress = currentProgress;
        this.completed = completed;
        this.completionTime = completionTime;
        this.rewardClaimed = rewardClaimed;
    }

    public String getQuestId() {
        return questId;
    }

    public int getCurrentProgress() {
        return currentProgress;
    }

    public void setCurrentProgress(int currentProgress) {
        this.currentProgress = currentProgress;
    }

    public void addProgress(int amount) {
        this.currentProgress += amount;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public long getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(long completionTime) {
        this.completionTime = completionTime;
    }

    public boolean isRewardClaimed() {
        return rewardClaimed;
    }

    public void setRewardClaimed(boolean rewardClaimed) {
        this.rewardClaimed = rewardClaimed;
    }
}
