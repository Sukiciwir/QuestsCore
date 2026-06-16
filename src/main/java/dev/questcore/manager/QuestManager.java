package dev.questcore.manager;

import dev.questcore.QuestCore;
import dev.questcore.model.Quest;
import dev.questcore.model.QuestCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class QuestManager {
    private final QuestCore plugin;
    private final Map<String, Quest> questCache;

    public QuestManager(QuestCore plugin) {
        this.plugin = plugin;
        this.questCache = new HashMap<>();
    }

    public void registerQuest(Quest quest) {
        questCache.put(quest.getId(), quest);
    }

    public Quest getQuest(String id) {
        return questCache.get(id);
    }

    public List<Quest> getAllQuests() {
        return new ArrayList<>(questCache.values());
    }

    public List<Quest> getQuestsByCategory(QuestCategory category) {
        return questCache.values().stream()
                .filter(quest -> quest.getCategory() == category)
                .collect(Collectors.toList());
    }

    public void loadQuestsFromConfig() {
        questCache.clear();
        
        java.io.File file = new java.io.File(plugin.getDataFolder(), "quests.yml");
        if (!file.exists()) {
            plugin.saveResource("quests.yml", false);
        }
        
        org.bukkit.configuration.file.YamlConfiguration config = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(file);
        org.bukkit.configuration.ConfigurationSection questsSection = config.getConfigurationSection("quests");
        
        if (questsSection == null) return;
        
        for (String key : questsSection.getKeys(false)) {
            org.bukkit.configuration.ConfigurationSection qSec = questsSection.getConfigurationSection(key);
            if (qSec == null) continue;
            
            String name = qSec.getString("name", "Unknown Quest");
            List<String> description = qSec.getStringList("description");
            QuestCategory category = QuestCategory.valueOf(qSec.getString("category", "DAILY").toUpperCase());
            dev.questcore.model.QuestDifficulty difficulty = dev.questcore.model.QuestDifficulty.valueOf(qSec.getString("difficulty", "EASY").toUpperCase());
            int requiredAmount = qSec.getInt("required_amount", 1);
            List<String> tags = qSec.getStringList("tags");
            
            List<dev.questcore.model.Reward> rewards = new ArrayList<>();
            List<Map<?, ?>> rewardsList = qSec.getMapList("rewards");
            for (Map<?, ?> rewMap : rewardsList) {
                @SuppressWarnings("unchecked")
                Map<String, Object> reward = (Map<String, Object>) rewMap; 
                
                String rCategory = (String) reward.getOrDefault("category", "money");
                double rAmount = ((Number) reward.getOrDefault("amount", 0)).doubleValue();
                String rExtraData = (String) reward.getOrDefault("extra_data", null);
                rewards.add(new dev.questcore.model.Reward(rCategory, rAmount, rExtraData));
            }
            
            String permission = qSec.getString("permission", null);
            Quest quest = new Quest(key, name, description, category, difficulty, requiredAmount, rewards, tags, permission);
            registerQuest(quest);
        }
        
        plugin.getLogger().info("Loaded " + questCache.size() + " quests.");
    }
}
