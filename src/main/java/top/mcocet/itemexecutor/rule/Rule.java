package top.mcocet.itemexecutor.rule;

import top.mcocet.itemexecutor.action.Action;
import top.mcocet.itemexecutor.condition.*;
import top.mcocet.itemexecutor.timer.ConditionTimer;
import top.mcocet.itemexecutor.timer.RuleTimer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 规则类：整合多个条件和多个动作
 * 当所有条件都满足时，依次执行所有动作
 */
public class Rule {

    private final String id;                    // 规则唯一标识
    private final String name;                  // 规则名称（用于展示）
    private final List<Condition> conditions;   // 条件列表（需全部满足）
    private final List<Action> actions;         // 动作列表（依次执行）
    private final int cooldown;                 // 冷却时间（tick）
    private final boolean enabled;              // 是否启用

    // 运行时状态
    private final java.util.Map<String, Long> lastExecuteTime = new java.util.HashMap<>();
    // 规则计时器（可选）
    private RuleTimer ruleTimer;

    public Rule(String id, String name, List<Condition> conditions, List<Action> actions) {
        this(id, name, conditions, actions, 0, true);
    }

    public Rule(String id, String name, List<Condition> conditions, List<Action> actions, int cooldown, boolean enabled) {
        this.id = id;
        this.name = name;
        this.conditions = conditions != null ? conditions : new ArrayList<>();
        this.actions = actions != null ? actions : new ArrayList<>();
        this.cooldown = cooldown;
        this.enabled = enabled;
    }

    /**
     * 设置规则计时器
     */
    public void setRuleTimer(RuleTimer ruleTimer) {
        this.ruleTimer = ruleTimer;
    }

    /**
     * 获取规则计时器
     */
    public RuleTimer getRuleTimer() {
        return ruleTimer;
    }

    /**
     * 检查规则是否使用了计时器
     */
    public boolean hasTimer() {
        return ruleTimer != null && ruleTimer.hasTimers();
    }

    /**
     * 检测玩家是否满足此规则的所有条件
     * 如果规则有计时器，会先检查计时条件是否已触发
     *
     * @param player 待检测的玩家
     * @return 如果所有条件都满足返回 true
     */
    public boolean checkConditions(org.bukkit.entity.Player player) {
        if (!enabled || player == null) {
            return false;
        }

        // 如果有计时器，先检查计时条件
        if (hasTimer()) {
            if (!ruleTimer.check(player)) {
                return false;
            }
            // 计时条件已满足，继续检查其他普通条件
            for (Condition condition : conditions) {
                // 跳过已有计时器的条件（已在 ruleTimer.check 中检测）
                if (ruleTimer.getTimerForCondition(condition) != null) {
                    continue;
                }
                if (!condition.check(player)) {
                    return false;
                }
            }
            return true;
        }

        // 没有计时器，正常检测所有条件
        for (Condition condition : conditions) {
            if (!condition.check(player)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 检测玩家是否满足此规则的所有条件（支持指令元系统）
     * 被禁用的条件指令元默认返回 true
     * 如果规则有计时器，会先检查计时条件是否已触发
     *
     * @param player 待检测的玩家
     * @param metaRegistry 指令元注册表
     * @return 如果所有条件都满足返回 true
     */
    public boolean checkConditionsWithMeta(org.bukkit.entity.Player player, top.mcocet.itemexecutor.meta.MetaRegistry metaRegistry) {
        if (!enabled || player == null) {
            return false;
        }

        // 如果有计时器，先检查计时条件
        if (hasTimer()) {
            if (!ruleTimer.check(player)) {
                return false;
            }
            // 计时条件已满足，继续检查其他普通条件
            for (Condition condition : conditions) {
                // 跳过已有计时器的条件
                if (ruleTimer.getTimerForCondition(condition) != null) {
                    continue;
                }
                // 检查指令元禁用状态
                top.mcocet.itemexecutor.meta.ConditionMeta meta = findConditionMeta(metaRegistry, condition);
                if (meta != null && meta.isDisabled()) {
                    continue;
                }
                if (!condition.check(player)) {
                    return false;
                }
            }
            return true;
        }

        // 没有计时器，正常检测所有条件
        for (Condition condition : conditions) {
            top.mcocet.itemexecutor.meta.ConditionMeta meta = findConditionMeta(metaRegistry, condition);
            if (meta != null && meta.isDisabled()) {
                continue;
            }
            if (!condition.check(player)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 查找条件对应的指令元
     */
    private top.mcocet.itemexecutor.meta.ConditionMeta findConditionMeta(
            top.mcocet.itemexecutor.meta.MetaRegistry metaRegistry, Condition condition) {
        // 遍历所有条件指令元，查找匹配的
        for (top.mcocet.itemexecutor.meta.ConditionMeta meta : metaRegistry.getAllConditionMetas()) {
            if (meta.getCondition().getClass().equals(condition.getClass())) {
                // 进一步检查具体类型是否匹配
                if (condition instanceof BehaviorCondition) {
                    if (((BehaviorCondition) condition).getBehaviorType() ==
                            ((BehaviorCondition) meta.getCondition()).getBehaviorType()) {
                        return meta;
                    }
                } else if (condition instanceof ItemCondition) {
                    if (((ItemCondition) condition).getMaterial() ==
                            ((ItemCondition) meta.getCondition()).getMaterial()) {
                        return meta;
                    }
                } else if (condition instanceof StatusCondition) {
                    if (((StatusCondition) condition).getStatusType() ==
                            ((StatusCondition) meta.getCondition()).getStatusType()) {
                        return meta;
                    }
                } else if (condition instanceof DamageCondition) {
                    if (((DamageCondition) condition).getDamageType() ==
                            ((DamageCondition) meta.getCondition()).getDamageType()) {
                        return meta;
                    }
                } else if (condition instanceof LocationCondition) {
                    if (((LocationCondition) condition).getLocationType() ==
                            ((LocationCondition) meta.getCondition()).getLocationType()) {
                        return meta;
                    }
                } else if (condition instanceof TimeCondition) {
                    if (((TimeCondition) condition).getTimeType() ==
                            ((TimeCondition) meta.getCondition()).getTimeType()) {
                        return meta;
                    }
                } else if (condition instanceof InteractCondition) {
                    if (((InteractCondition) condition).getInteractType() ==
                            ((InteractCondition) meta.getCondition()).getInteractType()) {
                        return meta;
                    }
                } else if (condition instanceof TargetCondition) {
                    if (((TargetCondition) condition).getTargetType() ==
                            ((TargetCondition) meta.getCondition()).getTargetType()) {
                        return meta;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 检查玩家是否处于冷却中
     *
     * @param player 玩家
     * @return 如果在冷却中返回 true
     */
    public boolean isOnCooldown(org.bukkit.entity.Player player) {
        if (cooldown <= 0) {
            return false;
        }
        Long lastTime = lastExecuteTime.get(player.getUniqueId().toString());
        if (lastTime == null) {
            return false;
        }
        return System.currentTimeMillis() - lastTime < cooldown * 50L;
    }

    /**
     * 执行此规则的所有动作
     *
     * @param player 目标玩家
     */
    public void executeActions(org.bukkit.entity.Player player) {
        if (player == null || !enabled) {
            return;
        }
        // 更新冷却时间
        lastExecuteTime.put(player.getUniqueId().toString(), System.currentTimeMillis());
        // 依次执行所有动作
        for (Action action : actions) {
            try {
                action.execute(player);
            } catch (Exception e) {
                org.bukkit.Bukkit.getLogger().warning("[ItemExecutor] 执行动作 " + action.getType() + " 时出错: " + e.getMessage());
            }
        }
    }

    /**
     * 执行此规则的所有动作（支持指令元系统）
     * 被禁用的动作指令元不会执行
     *
     * @param player 目标玩家
     * @param metaRegistry 指令元注册表
     */
    public void executeActionsWithMeta(org.bukkit.entity.Player player, top.mcocet.itemexecutor.meta.MetaRegistry metaRegistry) {
        if (player == null || !enabled) {
            return;
        }
        // 更新冷却时间
        lastExecuteTime.put(player.getUniqueId().toString(), System.currentTimeMillis());
        // 依次执行所有动作
        for (Action action : actions) {
            // 检查动作指令元是否被禁用
            top.mcocet.itemexecutor.meta.ActionMeta meta = findActionMeta(metaRegistry, action);
            if (meta != null && meta.isDisabled()) {
                continue;
            }
            try {
                action.execute(player);
            } catch (Exception e) {
                org.bukkit.Bukkit.getLogger().warning("[ItemExecutor] 执行动作 " + action.getType() + " 时出错: " + e.getMessage());
            }
        }
    }

    /**
     * 查找动作对应的指令元
     */
    private top.mcocet.itemexecutor.meta.ActionMeta findActionMeta(
            top.mcocet.itemexecutor.meta.MetaRegistry metaRegistry, Action action) {
        // 遍历所有动作指令元，查找匹配的
        for (top.mcocet.itemexecutor.meta.ActionMeta meta : metaRegistry.getAllActionMetas()) {
            if (meta.getAction().getClass().equals(action.getClass())) {
                return meta;
            }
        }
        return null;
    }

    /**
     * 检测并执行规则（如果条件满足且不在冷却中）
     *
     * @param player 目标玩家
     * @return 如果执行了动作返回 true
     */
    public boolean checkAndExecute(org.bukkit.entity.Player player) {
        if (!checkConditions(player)) {
            return false;
        }
        if (isOnCooldown(player)) {
            return false;
        }
        executeActions(player);
        return true;
    }

    /**
     * 检测并执行规则（支持指令元系统）
     *
     * @param player 目标玩家
     * @param metaRegistry 指令元注册表
     * @return 如果执行了动作返回 true
     */
    public boolean checkAndExecuteWithMeta(org.bukkit.entity.Player player, top.mcocet.itemexecutor.meta.MetaRegistry metaRegistry) {
        if (!checkConditionsWithMeta(player, metaRegistry)) {
            return false;
        }
        if (isOnCooldown(player)) {
            return false;
        }
        executeActionsWithMeta(player, metaRegistry);
        return true;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Condition> getConditions() {
        return conditions;
    }

    public List<Action> getActions() {
        return actions;
    }

    public int getCooldown() {
        return cooldown;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 获取规则描述信息
     */
    /**
     * 清理玩家计时器数据（玩家退出时调用）
     */
    public void clearPlayerTimer(UUID uuid) {
        if (ruleTimer != null) {
            ruleTimer.clearPlayer(uuid);
        }
    }

    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("规则 [").append(id).append("] ").append(name).append("\n");
        sb.append("  条件数: ").append(conditions.size()).append("\n");
        sb.append("  动作数: ").append(actions.size()).append("\n");
        sb.append("  冷却: ").append(cooldown).append(" tick\n");
        sb.append("  计时器: ").append(hasTimer() ? ruleTimer.getTimerCount() + " 个" : "无").append("\n");
        sb.append("  状态: ").append(enabled ? "启用" : "禁用");
        return sb.toString();
    }
}
