package dev.questcore.integration;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;

public class DiscoveryCoreHook {

    private static boolean enabled = false;
    private static Object discoveryApi;
    private static Method triggerDiscoveryMethod;

    public static void init() {
        if (Bukkit.getPluginManager().getPlugin("DiscoveryCore") != null) {
            try {
                Class<?> apiClass = Class.forName("dev.discoverycore.api.DiscoveryCoreAPI");
                Method getInstance = apiClass.getMethod("getInstance");
                discoveryApi = getInstance.invoke(null);

                triggerDiscoveryMethod = apiClass.getMethod("triggerDiscovery", Player.class, String.class);
                
                enabled = true;
            } catch (Exception e) {
                Bukkit.getLogger().warning("[QuestCore] Found DiscoveryCore but couldn't hook into its API via reflection.");
                enabled = false;
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void triggerDiscovery(Player player, String discoveryId) {
        if (!enabled || discoveryApi == null || triggerDiscoveryMethod == null) return;
        try {
            triggerDiscoveryMethod.invoke(discoveryApi, player, discoveryId);
        } catch (Exception e) {
            // silent fail
        }
    }
}
