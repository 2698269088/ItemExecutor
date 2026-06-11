package top.mcocet.itemexecutor.rule;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import top.mcocet.itemexecutor.ItemExecutor;
import top.mcocet.itemexecutor.meta.MetaRegistry;
import top.mcocet.itemexecutor.scheduler.SchedulerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 规则管理器：管理所有规则，提供规则的注册、注销、查询和批量执行功能
 */
public class RuleManager {

    private final List<Rule> rules = new ArrayList<>();
    private MetaRegistry metaRegistry;
    private SchedulerAdapter scheduler;

    /**
     * 设置指令元注册表
     */
    public void setMetaRegistry(MetaRegistry metaRegistry) {
        this.metaRegistry = metaRegistry;
    }

    /**
     * 设置调度器适配器（用于 Folia 兼容）
     */
    public void setScheduler(SchedulerAdapter scheduler) {
        this.scheduler = scheduler;
    }

    /**
     * 注册一条规则
     *
     * @param rule 要注册的规则
     */
    public void registerRule(Rule rule) {
        if (rule == null) {
            return;
        }
        // 如果已存在相同ID的规则，先移除旧的
        rules.removeIf(r -> r.getId().equals(rule.getId()));
        rules.add(rule);
    }

    /**
     * 注销一条规则
     *
     * @param ruleId 规则ID
     */
    public void unregisterRule(String ruleId) {
        rules.removeIf(r -> r.getId().equals(ruleId));
    }

    /**
     * 获取所有已注册的规则
     *
     * @return 规则列表
     */
    public List<Rule> getAllRules() {
        return new ArrayList<>(rules);
    }

    /**
     * 根据ID获取规则
     *
     * @param ruleId 规则ID
     * @return 规则对象，如果不存在返回 null
     */
    public Rule getRule(String ruleId) {
        for (Rule rule : rules) {
            if (rule.getId().equals(ruleId)) {
                return rule;
            }
        }
        return null;
    }

    /**
     * 清空所有规则
     */
    public void clearRules() {
        rules.clear();
    }

    /**
     * 对所有在线玩家执行规则检测
     * 每条规则会检测对应玩家，条件满足且不在冷却中时执行动作
     */
    public void checkAllPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            checkPlayer(player);
        }
    }

    /**
     * 对指定玩家执行所有规则的检测
     *
     * @param player 目标玩家
     */
    public void checkPlayer(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        for (Rule rule : rules) {
            try {
                // 先检查条件（在全局线程安全）
                boolean conditionsMet;
                if (metaRegistry != null) {
                    conditionsMet = rule.checkConditionsWithMeta(player, metaRegistry);
                } else {
                    conditionsMet = rule.checkConditions(player);
                }
                if (!conditionsMet) {
                    continue;
                }
                if (rule.isOnCooldown(player)) {
                    continue;
                }
                // 在玩家所在区域执行动作（Folia 安全）
                if (scheduler != null && scheduler.isFolia()) {
                    scheduler.runPlayerTask(player, () -> {
                        if (metaRegistry != null) {
                            rule.executeActionsWithMeta(player, metaRegistry);
                        } else {
                            rule.executeActions(player);
                        }
                    });
                } else {
                    if (metaRegistry != null) {
                        rule.executeActionsWithMeta(player, metaRegistry);
                    } else {
                        rule.executeActions(player);
                    }
                }
            } catch (Exception e) {
                Bukkit.getLogger().warning("[ItemExecutor] 检测规则 " + rule.getId() + " 时出错: " + e.getMessage());
            }
        }
    }

    /**
     * 清理玩家的计时器数据（玩家退出时调用）
     *
     * @param player 退出的玩家
     */
    public void clearPlayerTimers(Player player) {
        if (player == null) {
            return;
        }
        for (Rule rule : rules) {
            rule.clearPlayerTimer(player.getUniqueId());
        }
    }

    /**
     * 获取当前规则数量
     *
     * @return 规则数量
     */
    public int getRuleCount() {
        return rules.size();
    }
}
