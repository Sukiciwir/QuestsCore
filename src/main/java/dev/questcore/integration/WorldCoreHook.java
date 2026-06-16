package dev.questcore.integration;

import org.bukkit.Bukkit;

import java.lang.reflect.Method;

public class WorldCoreHook {

    private static boolean enabled = false;
    private static Object worldCoreApi;
    private static Method getSeasonModifierMethod;
    private static Method getEventModifierMethod;

    public static void init() {
        if (Bukkit.getPluginManager().getPlugin("WorldCore") != null) {
            try {
                // Assuming WorldCore has a main API class
                Class<?> apiClass = Class.forName("dev.worldcore.api.WorldCoreAPI");
                Method getInstance = apiClass.getMethod("getInstance");
                worldCoreApi = getInstance.invoke(null);

                getSeasonModifierMethod = apiClass.getMethod("getSeasonModifier", String.class);
                getEventModifierMethod = apiClass.getMethod("getEventModifier", String.class);
                
                enabled = true;
            } catch (Exception e) {
                Bukkit.getLogger().warning("[QuestCore] Found WorldCore but couldn't hook into its API via reflection.");
                enabled = false;
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Gets a multiplier for a specific activity (e.g. "FISHING", "FARMING", "COMBAT", "MINING")
     */
    public static double getMultiplier(String activityType) {
        if (!enabled || worldCoreApi == null) return 1.0;
        
        double seasonMod = 1.0;
        double eventMod = 1.0;
        
        try {
            if (getSeasonModifierMethod != null) {
                seasonMod = (double) getSeasonModifierMethod.invoke(worldCoreApi, activityType);
            }
            if (getEventModifierMethod != null) {
                eventMod = (double) getEventModifierMethod.invoke(worldCoreApi, activityType);
            }
        } catch (Exception e) {
            // fallback
        }
        
        return seasonMod * eventMod; // e.g. 1.25 * 1.50
    }
}
