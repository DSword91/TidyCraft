package com.tidycraft;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CommandHandler implements CommandExecutor, TabCompleter {

    private final TidyCraft plugin;
    private final ConfigManager configManager;
    private final CleanTask cleanTask;

    private static final List<String> SUB_COMMANDS = Arrays.asList(
            "clean", "cleanitems", "cleanmobs", "reload", "status", "help"
    );

    public CommandHandler(TidyCraft plugin, ConfigManager configManager, CleanTask cleanTask) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.cleanTask = cleanTask;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "clean":
                return handleClean(sender);
            case "cleanitems":
                return handleCleanItems(sender);
            case "cleanmobs":
                return handleCleanMobs(sender);
            case "reload":
                return handleReload(sender);
            case "status":
                return handleStatus(sender);
            case "help":
                sendHelp(sender);
                return true;
            default:
                sender.sendMessage(colorize("&c未知子命令。使用 /tc help 查看帮助。"));
                return true;
        }
    }

    private boolean handleClean(CommandSender sender) {
        if (!sender.hasPermission("tidycraft.clean")) {
            sender.sendMessage(colorize("&c你没有权限执行此命令！"));
            return true;
        }

        if (cleanTask.isCleaning()) {
            sender.sendMessage(colorize("&e清扫正在进行中，请稍候..."));
            return true;
        }

        sender.sendMessage(colorize("&a开始清扫...（含倒计时公告）"));
        cleanTask.startCleanWithCountdown();
        return true;
    }

    private boolean handleCleanItems(CommandSender sender) {
        if (!sender.hasPermission("tidycraft.clean")) {
            sender.sendMessage(colorize("&c你没有权限执行此命令！"));
            return true;
        }

        if (cleanTask.isCleaning()) {
            sender.sendMessage(colorize("&e清扫正在进行中，请稍候..."));
            return true;
        }

        sender.sendMessage(colorize("&a立即清扫地面物品..."));
        cleanTask.executeCleanNow();
        return true;
    }

    private boolean handleCleanMobs(CommandSender sender) {
        if (!sender.hasPermission("tidycraft.clean")) {
            sender.sendMessage(colorize("&c你没有权限执行此命令！"));
            return true;
        }

        if (cleanTask.isCleaning()) {
            sender.sendMessage(colorize("&e清扫正在进行中，请稍候..."));
            return true;
        }

        sender.sendMessage(colorize("&a立即清扫无用生物..."));
        cleanTask.executeCleanNow();
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("tidycraft.admin")) {
            sender.sendMessage(colorize("&c你没有权限执行此命令！"));
            return true;
        }

        // 重载配置
        configManager.loadConfig();

        // 重启自动清扫
        cleanTask.stopAutoClean();
        if (configManager.isAutoCleanEnabled()) {
            cleanTask.startAutoClean();
        }

        sender.sendMessage(colorize("&a[TidyCraft] 配置已重新加载！"));
        return true;
    }

    private boolean handleStatus(CommandSender sender) {
        if (!sender.hasPermission("tidycraft.admin")) {
            sender.sendMessage(colorize("&c你没有权限执行此命令！"));
            return true;
        }

        sender.sendMessage(colorize("&6===== TidyCraft 状态 ====="));
        sender.sendMessage(colorize("&7自动清扫: " + (configManager.isAutoCleanEnabled() ? "&a启用" : "&c禁用")));
        sender.sendMessage(colorize("&7清扫间隔: &f" + configManager.getAutoCleanIntervalSeconds() + "秒"));
        sender.sendMessage(colorize("&7倒计时: &f" + configManager.getCountdownSeconds() + "秒"));
        sender.sendMessage(colorize("&7物品清理: " + (configManager.isCleanItemsEnabled() ? "&a启用" : "&c禁用")));
        sender.sendMessage(colorize("&7生物清理: " + (configManager.isCleanMobsEnabled() ? "&a启用" : "&c禁用")));
        sender.sendMessage(colorize("&7当前状态: " + (cleanTask.isCleaning() ? "&e清扫中..." : "&a空闲")));
        sender.sendMessage(colorize("&6========================"));
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(colorize("&6===== TidyCraft 帮助 ====="));
        sender.sendMessage(colorize("&e/tc clean &7- 手动触发清扫（含倒计时）"));
        sender.sendMessage(colorize("&e/tc cleanitems &7- 立即清扫地面物品"));
        sender.sendMessage(colorize("&e/tc cleanmobs &7- 立即清扫无用生物"));
        sender.sendMessage(colorize("&e/tc reload &7- 重载配置文件"));
        sender.sendMessage(colorize("&e/tc status &7- 查看插件状态"));
        sender.sendMessage(colorize("&e/tc help &7- 显示此帮助信息"));
        sender.sendMessage(colorize("&6========================="));
    }

    private String colorize(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return SUB_COMMANDS.stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
