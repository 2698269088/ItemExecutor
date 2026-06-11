package top.mcocet.itemexecutor.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import top.mcocet.itemexecutor.ItemExecutor;
import top.mcocet.itemexecutor.rule.Rule;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 指令补全器：为 /itemexecutor 指令提供 Tab 补全
 */
public class CommandTabCompleter implements TabCompleter {

    private final ItemExecutor plugin;
    private final List<String> subCommands = Arrays.asList(
            "reload", "rl",
            "reload-rule", "rlr",
            "delete-rule", "del",
            "create-rule", "cr",
            "list", "ls",
            "info", "i",
            "toggle", "t",
            "meta", "m",
            "help", "h"
    );

    public CommandTabCompleter(ItemExecutor plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // 补全子指令
            String input = args[0].toLowerCase();
            for (String sub : subCommands) {
                if (sub.startsWith(input)) {
                    completions.add(sub);
                }
            }
        } else if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            String input = args[1].toLowerCase();

            // meta 子指令补全
            if (subCommand.equals("meta") || subCommand.equals("m")) {
                List<String> metaSubs = Arrays.asList("list", "ls", "disable", "dis", "enable", "en", "info", "i");
                for (String sub : metaSubs) {
                    if (sub.startsWith(input)) {
                        completions.add(sub);
                    }
                }
                return completions;
            }

            // 补全规则名
            if (subCommand.equals("reload-rule") || subCommand.equals("rlr") ||
                subCommand.equals("delete-rule") || subCommand.equals("del") ||
                subCommand.equals("info") || subCommand.equals("i") ||
                subCommand.equals("toggle") || subCommand.equals("t")) {

                // 从已加载的规则补全
                for (Rule rule : plugin.getRuleManager().getAllRules()) {
                    if (rule.getId().toLowerCase().startsWith(input)) {
                        completions.add(rule.getId());
                    }
                }

                // 从规则文件夹中的文件补全
                File rulesFolder = plugin.getConfigLoader().getRulesFolder();
                if (rulesFolder != null && rulesFolder.exists()) {
                    File[] files = rulesFolder.listFiles((dir, name) -> name.endsWith(".yml"));
                    if (files != null) {
                        for (File file : files) {
                            String ruleId = file.getName().replace(".yml", "");
                            if (ruleId.toLowerCase().startsWith(input) && !completions.contains(ruleId)) {
                                completions.add(ruleId);
                            }
                        }
                    }
                }
            }
        } else if (args.length == 3) {
            String subCommand = args[0].toLowerCase();
            String metaSub = args[1].toLowerCase();
            String input = args[2].toLowerCase();

            // meta list 的参数补全
            if ((subCommand.equals("meta") || subCommand.equals("m")) &&
                (metaSub.equals("list") || metaSub.equals("ls"))) {
                List<String> filters = Arrays.asList("all", "condition", "c", "action", "a");
                for (String filter : filters) {
                    if (filter.startsWith(input)) {
                        completions.add(filter);
                    }
                }
                return completions;
            }

            // meta disable/enable/info 的 metaId 补全
            if ((subCommand.equals("meta") || subCommand.equals("m")) &&
                (metaSub.equals("disable") || metaSub.equals("dis") ||
                 metaSub.equals("enable") || metaSub.equals("en") ||
                 metaSub.equals("info") || metaSub.equals("i"))) {

                // 条件指令元ID补全
                for (String metaId : plugin.getMetaRegistry().getConditionMetaIds()) {
                    if (metaId.toLowerCase().startsWith(input)) {
                        completions.add(metaId);
                    }
                }
                // 动作指令元ID补全
                for (String metaId : plugin.getMetaRegistry().getActionMetaIds()) {
                    if (metaId.toLowerCase().startsWith(input)) {
                        completions.add(metaId);
                    }
                }
            }
        }

        return completions;
    }
}
