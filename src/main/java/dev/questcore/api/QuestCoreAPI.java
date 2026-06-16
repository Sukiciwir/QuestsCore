package dev.questcore.api;

import org.bukkit.entity.Player;
import java.util.List;
import java.util.UUID;

public interface QuestCoreAPI {

    /**
     * Registers a custom quest type.
     * @param typeId The unique ID of the quest type.
     */
    void registerQuestType(String typeId);

    /**
     * Manually completes a quest for a player.
     * @param player The player.
     * @param questId The ID of the quest.
     */
    void completeQuest(Player player, String questId);

    /**
     * Gets the progress of a specific quest for a player.
     * @param uuid The UUID of the player.
     * @param questId The ID of the quest.
     * @return The current progress.
     */
    int getPlayerProgress(UUID uuid, String questId);

    /**
     * Retrieves the history of completed quests for a player.
     * @param uuid The UUID of the player.
     * @return A list of completed quest IDs.
     */
    List<String> getQuestHistory(UUID uuid);
    
}
