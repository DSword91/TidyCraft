package com.tidycraft;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class TidyCraft extends JavaPlugin {

    private static TidyCraft instance;
    private ConfigManager configManager;
    private CleanTask cleanTask;

    @Override
    public void onEnable() {
        instance = this;

        // 保存默认配置
        saveDefaultConfig();

        // 初始化配置管理器
        configManager = new ConfigManager(this);

        // 初始化清扫任务
        cleanTask = new CleanTask(this, configManager);

        // 注册命令
        CommandHandler commandHandler = new CommandHandler(this, configManager, cleanTask);
        getCommand("tidycraft").setExecutor(commandHandler);
        getCommand("tidycraft").setTabCompleter(commandHandler);

        // 启动自动清扫定时器
        if (configManager.isAutoCleanEnabled()) {
            cleanTask.startAutoClean();
        }

        getLogger().info("§a[TidyCraft] 插件已成功加载！地面清扫系统就绪。");
    }

    @Override
    public void onDisable() {
        if (cleanTask != null) {
            cleanTask.stopAutoClean();
        }
        getLogger().info("§c[TidyCraft] 插件已卸载！");
    }

    public static TidyCraft getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CleanTask getCleanTask() {
        return cleanTask;
    }
}
