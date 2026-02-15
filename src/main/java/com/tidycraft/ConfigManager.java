package com.tidycraft;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigManager {

    private final TidyCraft plugin;

    // 自动清扫设置
    private boolean autoCleanEnabled;
    private int autoCleanIntervalSeconds;
    private int countdownSeconds;

    // 物品清扫设置
    private boolean cleanItemsEnabled;
    private boolean itemUseWhitelist; // true=白名单模式, false=黑名单模式
    private Set<Material> itemWhitelist;
    private Set<Material> itemBlacklist;

    // 生物清扫设置
    private boolean cleanMobsEnabled;
    private boolean mobUseWhitelist;
    private Set<EntityType> mobWhitelist;
    private Set<EntityType> mobBlacklist;

    // 消息设置
    private String prefixMsg;
    private String countdownMsg;
    private String cleanCompleteItemMsg;
    private String cleanCompleteMobMsg;
    private String cleanCompleteAllMsg;

    // 每tick处理数量（防卡服）
    private int itemsPerTick;
    private int mobsPerTick;

    public ConfigManager(TidyCraft plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        // 自动清扫
        autoCleanEnabled = config.getBoolean("auto-clean.enabled", true);
        autoCleanIntervalSeconds = config.getInt("auto-clean.interval-seconds", 300);
        countdownSeconds = config.getInt("auto-clean.countdown-seconds", 10);

        // 物品清扫
        cleanItemsEnabled = config.getBoolean("clean-items.enabled", true);
        itemUseWhitelist = config.getBoolean("clean-items.use-whitelist", false);
        itemsPerTick = config.getInt("clean-items.items-per-tick", 50);

        itemWhitelist = new HashSet<>();
        for (String name : config.getStringList("clean-items.whitelist")) {
            try {
                itemWhitelist.add(Material.valueOf(name.toUpperCase()));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("[TidyCraft] 无效的物品类型（白名单）: " + name);
            }
        }

        itemBlacklist = new HashSet<>();
        for (String name : config.getStringList("clean-items.blacklist")) {
            try {
                itemBlacklist.add(Material.valueOf(name.toUpperCase()));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("[TidyCraft] 无效的物品类型（黑名单）: " + name);
            }
        }

        // 生物清扫
        cleanMobsEnabled = config.getBoolean("clean-mobs.enabled", true);
        mobUseWhitelist = config.getBoolean("clean-mobs.use-whitelist", false);
        mobsPerTick = config.getInt("clean-mobs.mobs-per-tick", 30);

        mobWhitelist = new HashSet<>();
        for (String name : config.getStringList("clean-mobs.whitelist")) {
            try {
                mobWhitelist.add(EntityType.valueOf(name.toUpperCase()));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("[TidyCraft] 无效的生物类型（白名单）: " + name);
            }
        }

        mobBlacklist = new HashSet<>();
        for (String name : config.getStringList("clean-mobs.blacklist")) {
            try {
                mobBlacklist.add(EntityType.valueOf(name.toUpperCase()));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("[TidyCraft] 无效的生物类型（黑名单）: " + name);
            }
        }

        // 消息
        prefixMsg = colorize(config.getString("messages.prefix", "&8[&a清扫大师&8] &r"));
        countdownMsg = colorize(config.getString("messages.countdown", "&e{seconds} &7秒后将清扫地面垃圾..."));
        cleanCompleteItemMsg = colorize(config.getString("messages.clean-complete-items", "&a成功清理了 &f{count} &a个地面物品！"));
        cleanCompleteMobMsg = colorize(config.getString("messages.clean-complete-mobs", "&a成功清理了 &f{count} &a个无用生物！"));
        cleanCompleteAllMsg = colorize(config.getString("messages.clean-complete-all", "&a本次清扫完成！共清理 &f{items} &a个物品和 &f{mobs} &a个生物。"));
    }

    private String colorize(String msg) {
        if (msg == null) return "";
        return msg.replace("&", "§");
    }

    // ============ 判断是否应该清扫某物品 ============
    public boolean shouldCleanItem(Material material) {
        if (itemUseWhitelist) {
            // 白名单模式：只清扫白名单内的物品
            return itemWhitelist.contains(material);
        } else {
            // 黑名单模式：清扫除黑名单外的所有物品
            return !itemBlacklist.contains(material);
        }
    }

    // ============ 判断是否应该清扫某生物 ============
    public boolean shouldCleanMob(EntityType entityType) {
        if (mobUseWhitelist) {
            return mobWhitelist.contains(entityType);
        } else {
            return !mobBlacklist.contains(entityType);
        }
    }

    // ============ Getter 方法 ============
    public boolean isAutoCleanEnabled() { return autoCleanEnabled; }
    public int getAutoCleanIntervalSeconds() { return autoCleanIntervalSeconds; }
    public int getCountdownSeconds() { return countdownSeconds; }
    public boolean isCleanItemsEnabled() { return cleanItemsEnabled; }
    public boolean isCleanMobsEnabled() { return cleanMobsEnabled; }
    public String getPrefixMsg() { return prefixMsg; }
    public String getCountdownMsg() { return countdownMsg; }
    public String getCleanCompleteItemMsg() { return cleanCompleteItemMsg; }
    public String getCleanCompleteMobMsg() { return cleanCompleteMobMsg; }
    public String getCleanCompleteAllMsg() { return cleanCompleteAllMsg; }
    public int getItemsPerTick() { return itemsPerTick; }
    public int getMobsPerTick() { return mobsPerTick; }
}
