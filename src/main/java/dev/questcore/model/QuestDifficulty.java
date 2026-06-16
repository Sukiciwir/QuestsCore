package dev.questcore.model;

public enum QuestDifficulty {
    EASY(50, "Easy", "★"),
    MEDIUM(100, "Medium", "★★"),
    HARD(200, "Hard", "★★★"),
    ELITE(350, "Elite", "★★★★"),
    LEGENDARY(600, "Legendary", "★★★★★");

    private final int baseBpXp;
    private final String displayName;
    private final String stars;

    QuestDifficulty(int baseBpXp, String displayName, String stars) {
        this.baseBpXp = baseBpXp;
        this.displayName = displayName;
        this.stars = stars;
    }

    public int getBaseBpXp() {
        return baseBpXp;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getStars() {
        return stars;
    }
}
