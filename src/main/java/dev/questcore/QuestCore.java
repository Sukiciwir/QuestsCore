package dev.questcore;

import dev.questcore.database.DatabaseManager;
import dev.questcore.generator.QuestGenerator;
import dev.questcore.manager.PlayerManager;
import dev.questcore.manager.QuestManager;
import dev.questcore.manager.RewardManager;
import org.bukkit.plugin.java.JavaPlugin;

public class QuestCore extends JavaPlugin {

    private static QuestCore instance;
    private DatabaseManager databaseManager;
    private QuestManager questManager;
    private PlayerManager playerManager;
    private RewardManager rewardManager;
    private QuestGenerator questGenerator;

    @Override
    public void onEnable() {
        instance = this;
        
        getLogger().info("QuestCore has been enabled!");
        getLogger().info("Initializing The Adventure Layer...");
        
        saveDefaultConfig();
        
        // Initialize Database
        databaseManager = new DatabaseManager(this);
        databaseManager.init();

        // Initialize Managers
        questManager = new QuestManager(this);
        playerManager = new PlayerManager(this);
        rewardManager = new RewardManager(this);

        questManager.loadQuestsFromConfig();

        questGenerator = new QuestGenerator(this);

        // Register Listeners
        getServer().getPluginManager().registerEvents(new dev.questcore.listener.PlayerConnectionListener(this), this);
        getServer().getPluginManager().registerEvents(new dev.questcore.listener.QuestActionListener(this), this);

        // Register Commands
        dev.questcore.command.QuestCommand questCommand = new dev.questcore.command.QuestCommand(this);
        getCommand("questcore").setExecutor(questCommand);
        getCommand("questcore").setTabCompleter(questCommand);

        // Initialize Integrations
        dev.questcore.integration.BattlePassHook.init();
        dev.questcore.integration.PartiesHook.init();
        dev.questcore.integration.WorldCoreHook.init();
        dev.questcore.integration.DiscoveryCoreHook.init();
        dev.questcore.integration.PlaceholderAPIHook.init(this);
        
        // Start Tasks
        new dev.questcore.task.RolloverTask(this).runTaskTimer(this, 1200L, 1200L); // Check every minute
        
        getLogger().info("Integrations initialized!");
    }

    @Override
    public void onDisable() {
        getLogger().info("QuestCore has been disabled!");
        
        // TODO: Save all caches to database
        if (databaseManager != null) {
            databaseManager.close();
        }
    }

    public static QuestCore getInstance() {
        return instance;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public QuestManager getQuestManager() {
        return questManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public RewardManager getRewardManager() {
        return rewardManager;
    }

    public QuestGenerator getQuestGenerator() {
        return questGenerator;
    }
}
