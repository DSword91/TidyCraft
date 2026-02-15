package com.tidycraft;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.entity.ArmorStand;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CleanTask {

    private final TidyCraft plugin;
    private final ConfigManager config;
    private BukkitTask autoCleanTask;
    private boolean isCleaning = false;

    // 不应被清扫的生物类型（硬编码保护）
    private static final EntityType[] PROTECTED_TYPES = {
            EntityType.PLAYER,
            EntityType.ARMOR_STAND,
            EntityType.VILLAGER,
            EntityType.WANDERING_TRADER,
            EntityType.ITEM_FRAME,
            EntityType.GLOW_ITEM_FRAME,
            EntityType.PAINTING,
            EntityType.ENDER_DRAGON,
            EntityType.WITHER
    };

    public CleanTask(TidyCraft plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    /**
     * 启动自动清扫定时器
     */
    public void startAutoClean() {
        stopAutoClean(); // 先停止旧的

        long intervalTicks = config.getAutoCleanIntervalSeconds() * 20L;
        autoCleanTask = new BukkitRunnable() {
            @Override
            public void run() {
                startCleanWithCountdown();
            }
        }.runTaskTimer(plugin, intervalTicks, intervalTicks);

        plugin.getLogger().info("自动清扫已启动，间隔: " + config.getAutoCleanIntervalSeconds() + "秒");
    }

    /**
     * 停止自动清扫定时器
     */
    public void stopAutoClean() {
        if (autoCleanTask != null) {
            autoCleanTask.cancel();
            autoCleanTask = null;
        }
    }

    /**
     * 带倒计时的清扫
     */
    public void startCleanWithCountdown() {
        if (isCleaning) {
            return; // 防止重复执行
        }

        int countdown = config.getCountdownSeconds();
        if (countdown <= 0) {
            executeClean();
            return;
        }

        // 倒计时公告
        new BukkitRunnable() {
            int remaining = countdown;

            @Override
            public void run() {
                if (remaining <= 0) {
                    cancel();
                    executeClean();
                    return;
                }

                // 只在特定时间点发公告: 10, 5, 4, 3, 2, 1
                if (remaining == countdown || remaining <= 5) {
                    String msg = config.getPrefixMsg() +
                            config.getCountdownMsg().replace("{seconds}", String.valueOf(remaining));
                    Bukkit.broadcastMessage(msg);
                }
                remaining--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    /**
     * 立即执行清扫（无倒计时）
     */
    public void executeCleanNow() {
        if (isCleaning) return;
        executeClean();
    }

    /**
     * 核心清扫逻辑 - 分批处理，不卡服
     */
    private void executeClean() {
        isCleaning = true;

        // 收集所有世界中需要清理的实体
        List<Entity> itemsToRemove = new ArrayList<>();
        List<Entity> mobsToRemove = new ArrayList<>();

        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                // 物品清理
                if (config.isCleanItemsEnabled() && entity instanceof Item) {
                    Item item = (Item) entity;
                    if (config.shouldCleanItem(item.getItemStack().getType())) {
                        itemsToRemove.add(entity);
                    }
                    continue;
                }

                // 生物清理
                if (config.isCleanMobsEnabled() && entity instanceof LivingEntity) {
                    if (shouldRemoveMob(entity)) {
                        mobsToRemove.add(entity);
                    }
                }
            }
        }

        // 分批移除物品和生物，防止卡服
        removeBatched(itemsToRemove, mobsToRemove);
    }

    /**
     * 判断生物是否应该被清扫
     */
    private boolean shouldRemoveMob(Entity entity) {
        EntityType type = entity.getType();

        // 硬编码保护的类型
        for (EntityType protectedType : PROTECTED_TYPES) {
            if (type == protectedType) return false;
        }

        // 玩家永远不清
        if (entity instanceof Player) return false;

        // 已命名的生物不清
        if (entity.getCustomName() != null) return false;

        // 被驯服的动物不清
        if (entity instanceof Tameable && ((Tameable) entity).isTamed()) return false;

        // 骑乘中的实体不清 (乘客或载具)
        if (!entity.getPassengers().isEmpty() || entity.getVehicle() != null) return false;

        // 通过配置黑白名单判断
        return config.shouldCleanMob(type);
    }

    /**
     * 分批移除实体，每tick处理有限数量
     */
    private void removeBatched(List<Entity> items, List<Entity> mobs) {
        final Iterator<Entity> itemIter = items.iterator();
        final Iterator<Entity> mobIter = mobs.iterator();
        final int totalItems = items.size();
        final int totalMobs = mobs.size();
        final int[] removedItems = {0};
        final int[] removedMobs = {0};

        new BukkitRunnable() {
            @Override
            public void run() {
                // 每tick处理一批物品
                int itemCount = 0;
                while (itemIter.hasNext() && itemCount < config.getItemsPerTick()) {
                    Entity entity = itemIter.next();
                    if (entity.isValid() && !entity.isDead()) {
                        entity.remove();
                        removedItems[0]++;
                    }
                    itemCount++;
                }

                // 每tick处理一批生物
                int mobCount = 0;
                while (mobIter.hasNext() && mobCount < config.getMobsPerTick()) {
                    Entity entity = mobIter.next();
                    if (entity.isValid() && !entity.isDead()) {
                        entity.remove();
                        removedMobs[0]++;
                    }
                    mobCount++;
                }

                // 全部处理完毕
                if (!itemIter.hasNext() && !mobIter.hasNext()) {
                    cancel();
                    isCleaning = false;

                    // 广播清扫完成消息
                    String msg = config.getPrefixMsg() +
                            config.getCleanCompleteAllMsg()
                                    .replace("{items}", String.valueOf(removedItems[0]))
                                    .replace("{mobs}", String.valueOf(removedMobs[0]));
                    Bukkit.broadcastMessage(msg);

                    plugin.getLogger().info("清扫完成: 清理了 " + removedItems[0] + " 个物品, " + removedMobs[0] + " 个生物");
                }
            }
        }.runTaskTimer(plugin, 0L, 1L); // 每tick执行一次
    }

    public boolean isCleaning() {
        return isCleaning;
    }
}
