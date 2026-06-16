package dev.questcore.util;

public class ProgressUtil {

    private static final char COMPLETED_CHAR = '■';
    private static final char INCOMPLETE_CHAR = '□';
    private static final int BAR_LENGTH = 10;

    /**
     * Generates a progress bar like ■■■■■■□□□□
     */
    public static String getProgressBar(int current, int max) {
        if (max <= 0) return String.valueOf(COMPLETED_CHAR).repeat(BAR_LENGTH);
        
        float percentage = Math.min(1.0f, Math.max(0.0f, (float) current / max));
        int completedBars = Math.round(percentage * BAR_LENGTH);
        int incompleteBars = BAR_LENGTH - completedBars;

        return String.valueOf(COMPLETED_CHAR).repeat(completedBars) +
               String.valueOf(INCOMPLETE_CHAR).repeat(incompleteBars);
    }

    /**
     * Generates a percentage string, e.g. "60%"
     */
    public static String getPercentage(int current, int max) {
        if (max <= 0) return "100%";
        int percentage = Math.round(((float) current / max) * 100);
        return Math.min(100, Math.max(0, percentage)) + "%";
    }
}
