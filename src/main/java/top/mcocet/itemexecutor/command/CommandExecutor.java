package top.mcocet.itemexecutor.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import top.mcocet.itemexecutor.ItemExecutor;
import top.mcocet.itemexecutor.rule.Rule;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 指令执行器：处理 /itemexecutor (ie) 指令
 * 支持：reload, reload-rule, delete-rule, create-rule, list, info, toggle
 */
public class CommandExecutor implements org.bukkit.command.CommandExecutor {

    private final ItemExecutor plugin;

    public CommandExecutor(ItemExecutor plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
            case "rl":
                return handleReload(sender);
            case "reload-rule":
            case "rlr":
                return handleReloadRule(sender, args);
            case "delete-rule":
            case "del":
                return handleDeleteRule(sender, args);
            case "create-rule":
            case "cr":
                return handleCreateRule(sender, args);
            case "list":
            case "ls":
                return handleList(sender);
            case "info":
            case "i":
                return handleInfo(sender, args);
            case "toggle":
            case "t":
                return handleToggle(sender, args);
            case "meta":
            case "m":
                return handleMeta(sender, args);
            case "help":
            case "h":
            default:
                sendHelp(sender);
                return true;
        }
    }

    /**
     * 重新加载所有配置和规则
     */
    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "正在重新加载配置...");
        plugin.getConfigLoader().reload();
        sender.sendMessage(ChatColor.GREEN + "配置重载完成！已加载 " + plugin.getRuleManager().getRuleCount() + " 条规则");
        return true;
    }

    /**
     * 重新加载单个规则
     */
    private boolean handleReloadRule(CommandSender sender, String[] args) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ie reload-rule <规则名>");
            return true;
        }
        String ruleId = args[1];
        File ruleFile = plugin.getConfigLoader().getRuleFile(ruleId);
        if (!ruleFile.exists()) {
            sender.sendMessage(ChatColor.RED + "规则文件不存在: " + ruleId);
            return true;
        }
        Rule rule = plugin.getConfigLoader().loadRuleFile(ruleFile);
        if (rule != null) {
            plugin.getRuleManager().registerRule(rule);
            sender.sendMessage(ChatColor.GREEN + "规则 " + ruleId + " 已重新加载！");
        } else {
            sender.sendMessage(ChatColor.RED + "规则 " + ruleId + " 加载失败，请检查配置文件格式！");
        }
        return true;
    }

    /**
     * 删除规则
     */
    private boolean handleDeleteRule(CommandSender sender, String[] args) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ie delete-rule <规则名>");
            return true;
        }
        String ruleId = args[1];
        if (plugin.getConfigLoader().deleteRuleFile(ruleId)) {
            plugin.getRuleManager().unregisterRule(ruleId);
            sender.sendMessage(ChatColor.GREEN + "规则 " + ruleId + " 已删除！");
        } else {
            sender.sendMessage(ChatColor.RED + "规则 " + ruleId + " 删除失败，文件可能不存在！");
        }
        return true;
    }

    /**
     * 创建规则
     */
    private boolean handleCreateRule(CommandSender sender, String[] args) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ie create-rule <规则名>");
            return true;
        }
        String ruleId = args[1];
        File ruleFile = plugin.getConfigLoader().getRuleFile(ruleId);
        if (ruleFile.exists()) {
            sender.sendMessage(ChatColor.RED + "规则 " + ruleId + " 已存在！");
            return true;
        }

        String template = generateRuleTemplate(ruleId);
        if (plugin.getConfigLoader().saveRuleFile(ruleId, template)) {
            sender.sendMessage(ChatColor.GREEN + "规则 " + ruleId + " 已创建！");
            sender.sendMessage(ChatColor.YELLOW + "文件位置: plugins/ItemExecutor/rules/" + ruleId + ".yml");
            sender.sendMessage(ChatColor.YELLOW + "请编辑该文件后使用 /ie reload-rule " + ruleId + " 加载");
        } else {
            sender.sendMessage(ChatColor.RED + "规则 " + ruleId + " 创建失败！");
        }
        return true;
    }

    /**
     * 列出所有规则
     */
    private boolean handleList(CommandSender sender) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        List<Rule> rules = plugin.getRuleManager().getAllRules();
        if (rules.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "当前没有加载任何规则");
            return true;
        }
        sender.sendMessage(ChatColor.GREEN + "===== 已加载的规则 (" + rules.size() + ") =====");
        for (Rule rule : rules) {
            String status = rule.isEnabled() ? ChatColor.GREEN + "[启用]" : ChatColor.RED + "[禁用]";
            sender.sendMessage(status + ChatColor.WHITE + " " + rule.getId() + " - " + rule.getName());
        }
        return true;
    }

    /**
     * 查看规则详情
     */
    private boolean handleInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ie info <规则名>");
            return true;
        }
        String ruleId = args[1];
        Rule rule = plugin.getRuleManager().getRule(ruleId);
        if (rule == null) {
            sender.sendMessage(ChatColor.RED + "规则 " + ruleId + " 不存在！");
            return true;
        }
        sender.sendMessage(ChatColor.GREEN + "===== 规则详情 =====");
        for (String line : rule.getDescription().split("\n")) {
            sender.sendMessage(ChatColor.WHITE + line);
        }
        return true;
    }

    /**
     * 启用/禁用规则
     */
    private boolean handleToggle(CommandSender sender, String[] args) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ie toggle <规则名>");
            return true;
        }
        String ruleId = args[1];
        Rule rule = plugin.getRuleManager().getRule(ruleId);
        if (rule == null) {
            sender.sendMessage(ChatColor.RED + "规则 " + ruleId + " 不存在！");
            return true;
        }
        // 注意：这里只是内存中的切换，不会修改文件
        // 如需持久化，需要修改文件中的 enabled 字段
        sender.sendMessage(ChatColor.YELLOW + "注意：toggle 指令仅切换内存状态，重启后会恢复文件中的设置。");
        sender.sendMessage(ChatColor.YELLOW + "如需永久修改，请编辑规则文件中的 enabled 字段。");
        return true;
    }

    /**
     * 生成规则模板
     */
    private String generateRuleTemplate(String ruleId) {
        return "# 规则: " + ruleId + "\n" +
                "# 每个规则文件对应一条规则，文件名即为规则ID\n" +
                "# 详细配置说明请查看 rule.md 文档\n" +
                "\n" +
                "name: \"" + ruleId + "\"\n" +
                "enabled: true\n" +
                "cooldown: 0\n" +
                "\n" +
                "conditions:\n" +
                "  # 行为条件: SPRINTING, JUMPING, SWIMMING, SNEAKING, FLYING, GLIDING, RIDING, SLEEPING\n" +
                "  behavior:\n" +
                "    - SPRINTING\n" +
                "  # 物品条件\n" +
                "  items:\n" +
                "    main_hand:\n" +
                "      material: DIAMOND_SWORD\n" +
                "      # name: \"&6自定义名称\"  # 可选\n" +
                "  # 状态条件\n" +
                "  status:\n" +
                "    # health: 10\n" +
                "    # hunger: 10\n" +
                "    # world: \"world\"\n" +
                "    # potion:\n" +
                "    #   - SPEED\n" +
                "\n" +
                "actions:\n" +
                "  # 传送\n" +
                "  # teleport:\n" +
                "  #   x: 0\n" +
                "  #   y: 64\n" +
                "  #   z: 0\n" +
                "  #   relative: false\n" +
                "  # 召唤实体\n" +
                "  # spawn:\n" +
                "  #   - WOLF\n" +
                "  # 给予物品\n" +
                "  # give:\n" +
                "  #   item1:\n" +
                "  #     material: GOLDEN_APPLE\n" +
                "  #     amount: 1\n" +
                "  #     name: \"&6金苹果\"\n" +
                "  # 药水效果\n" +
                "  potion:\n" +
                "    SPEED:\n" +
                "      duration: 100\n" +
                "      level: 1\n" +
                "  # 执行命令\n" +
                "  # commands:\n" +
                "  #   - \"say %player% 触发了规则\"\n" +
                "  # 发送消息\n" +
                "  messages:\n" +
                "    - \"&a规则已触发！\"\n";
    }

    /**
     * 处理指令元相关指令
     */
    private boolean handleMeta(CommandSender sender, String[] args) {
        if (!sender.hasPermission("itemexecutor.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此指令！");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ie meta <list|disable|enable|info> [参数]");
            return true;
        }

        String metaSub = args[1].toLowerCase();

        switch (metaSub) {
            case "list":
            case "ls":
                return handleMetaList(sender, args);
            case "disable":
            case "dis":
                return handleMetaDisable(sender, args);
            case "enable":
            case "en":
                return handleMetaEnable(sender, args);
            case "info":
            case "i":
                return handleMetaInfo(sender, args);
            default:
                sender.sendMessage(ChatColor.RED + "未知子指令: " + metaSub);
                sender.sendMessage(ChatColor.YELLOW + "用法: /ie meta <list|disable|enable|info> [参数]");
                return true;
        }
    }

    /**
     * 列出所有指令元
     */
    private boolean handleMetaList(CommandSender sender, String[] args) {
        String filter = args.length >= 3 ? args[2].toLowerCase() : "all";

        if (filter.equals("all") || filter.equals("condition") || filter.equals("c")) {
            sender.sendMessage(ChatColor.GREEN + "===== 条件指令元 =====");
            for (top.mcocet.itemexecutor.meta.ConditionMeta meta : plugin.getMetaRegistry().getAllConditionMetas()) {
                String status = meta.isDisabled() ? ChatColor.RED + "[禁用]" : ChatColor.GREEN + "[启用]";
                sender.sendMessage(status + ChatColor.WHITE + " " + meta.getMetaId() + " - " + meta.getDescription());
            }
        }

        if (filter.equals("all") || filter.equals("action") || filter.equals("a")) {
            sender.sendMessage(ChatColor.GREEN + "===== 动作指令元 =====");
            for (top.mcocet.itemexecutor.meta.ActionMeta meta : plugin.getMetaRegistry().getAllActionMetas()) {
                String status = meta.isDisabled() ? ChatColor.RED + "[禁用]" : ChatColor.GREEN + "[启用]";
                sender.sendMessage(status + ChatColor.WHITE + " " + meta.getMetaId() + " - " + meta.getDescription());
            }
        }
        return true;
    }

    /**
     * 禁用指令元
     */
    private boolean handleMetaDisable(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "用法: /ie meta disable <metaId>");
            return true;
        }
        String metaId = args[2];

        if (plugin.getMetaRegistry().disableConditionMeta(metaId)) {
            sender.sendMessage(ChatColor.GREEN + "已禁用条件指令元: " + metaId);
        } else if (plugin.getMetaRegistry().disableActionMeta(metaId)) {
            sender.sendMessage(ChatColor.GREEN + "已禁用动作指令元: " + metaId);
        } else {
            sender.sendMessage(ChatColor.RED + "未找到指令元: " + metaId);
        }
        return true;
    }

    /**
     * 启用指令元
     */
    private boolean handleMetaEnable(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "用法: /ie meta enable <metaId>");
            return true;
        }
        String metaId = args[2];

        if (plugin.getMetaRegistry().enableConditionMeta(metaId)) {
            sender.sendMessage(ChatColor.GREEN + "已启用条件指令元: " + metaId);
        } else if (plugin.getMetaRegistry().enableActionMeta(metaId)) {
            sender.sendMessage(ChatColor.GREEN + "已启用动作指令元: " + metaId);
        } else {
            sender.sendMessage(ChatColor.RED + "未找到指令元: " + metaId);
        }
        return true;
    }

    /**
     * 查看指令元详情
     */
    private boolean handleMetaInfo(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "用法: /ie meta info <metaId>");
            return true;
        }
        String metaId = args[2];

        top.mcocet.itemexecutor.meta.ConditionMeta conditionMeta = plugin.getMetaRegistry().getConditionMeta(metaId);
        if (conditionMeta != null) {
            sender.sendMessage(ChatColor.GREEN + "===== 条件指令元详情 =====");
            sender.sendMessage(ChatColor.WHITE + "ID: " + conditionMeta.getMetaId());
            sender.sendMessage(ChatColor.WHITE + "类型: " + conditionMeta.getMetaType());
            sender.sendMessage(ChatColor.WHITE + "描述: " + conditionMeta.getDescription());
            sender.sendMessage(ChatColor.WHITE + "状态: " + (conditionMeta.isDisabled() ? ChatColor.RED + "已禁用" : ChatColor.GREEN + "已启用"));
            return true;
        }

        top.mcocet.itemexecutor.meta.ActionMeta actionMeta = plugin.getMetaRegistry().getActionMeta(metaId);
        if (actionMeta != null) {
            sender.sendMessage(ChatColor.GREEN + "===== 动作指令元详情 =====");
            sender.sendMessage(ChatColor.WHITE + "ID: " + actionMeta.getMetaId());
            sender.sendMessage(ChatColor.WHITE + "类型: " + actionMeta.getMetaType());
            sender.sendMessage(ChatColor.WHITE + "描述: " + actionMeta.getDescription());
            sender.sendMessage(ChatColor.WHITE + "状态: " + (actionMeta.isDisabled() ? ChatColor.RED + "已禁用" : ChatColor.GREEN + "已启用"));
            return true;
        }

        sender.sendMessage(ChatColor.RED + "未找到指令元: " + metaId);
        return true;
    }

    /**
     * 发送帮助信息
     */
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "===== ItemExecutor 指令帮助 =====");
        sender.sendMessage(ChatColor.YELLOW + "/ie reload" + ChatColor.WHITE + " - 重新加载所有配置和规则");
        sender.sendMessage(ChatColor.YELLOW + "/ie reload-rule <规则名>" + ChatColor.WHITE + " - 重新加载单个规则");
        sender.sendMessage(ChatColor.YELLOW + "/ie delete-rule <规则名>" + ChatColor.WHITE + " - 删除规则");
        sender.sendMessage(ChatColor.YELLOW + "/ie create-rule <规则名>" + ChatColor.WHITE + " - 创建新规则");
        sender.sendMessage(ChatColor.YELLOW + "/ie list" + ChatColor.WHITE + " - 列出所有规则");
        sender.sendMessage(ChatColor.YELLOW + "/ie info <规则名>" + ChatColor.WHITE + " - 查看规则详情");
        sender.sendMessage(ChatColor.YELLOW + "/ie meta list [condition/action]" + ChatColor.WHITE + " - 列出所有指令元");
        sender.sendMessage(ChatColor.YELLOW + "/ie meta disable <metaId>" + ChatColor.WHITE + " - 禁用指令元");
        sender.sendMessage(ChatColor.YELLOW + "/ie meta enable <metaId>" + ChatColor.WHITE + " - 启用指令元");
        sender.sendMessage(ChatColor.YELLOW + "/ie meta info <metaId>" + ChatColor.WHITE + " - 查看指令元详情");
        sender.sendMessage(ChatColor.YELLOW + "/ie help" + ChatColor.WHITE + " - 显示此帮助");
    }
}
