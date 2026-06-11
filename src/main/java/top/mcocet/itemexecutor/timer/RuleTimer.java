package top.mcocet.itemexecutor.timer;

import org.bukkit.entity.Player;
import top.mcocet.itemexecutor.condition.Condition;

import java.util.*;

/**
 * 规则计时器：管理一条规则中所有需要计时的条件
 * 当所有带计时器的条件都持续满足设定时间后，规则才被视为"可触发"
 */
public class RuleTimer {

    private final List<ConditionTimer> conditionTimers = new ArrayList<>();

    /**
     * 添加一个条件计时器
     *
     * @param conditionTimer 条件计时器
     */
    public void addConditionTimer(ConditionTimer conditionTimer) {
        conditionTimers.add(conditionTimer);
    }

    /**
     * 检查规则是否已满足（所有带计时器的条件都已触发）
     * 同时更新所有计时器的 tick 计数
     *
     * @param player 目标玩家
     * @return 如果所有计时条件都已触发返回 true
     */
    public boolean check(Player player) {
        // 先更新所有计时器的 tick
        for (ConditionTimer timer : conditionTimers) {
            timer.tick();
        }

        // 检查所有计时条件是否都已触发
        for (ConditionTimer timer : conditionTimers) {
            if (!timer.check(player)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 检查规则是否已满足（不更新 tick，仅查询当前状态）
     * 用于在 check 之后确认状态
     */
    public boolean isAllTriggered(Player player) {
        for (ConditionTimer timer : conditionTimers) {
            if (!timer.isTriggered(player)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取某个条件的计时器
     */
    public ConditionTimer getTimerForCondition(Condition condition) {
        for (ConditionTimer timer : conditionTimers) {
            if (timer.getCondition() == condition) {
                return timer;
            }
        }
        return null;
    }

    /**
     * 获取计时器数量
     */
    public int getTimerCount() {
        return conditionTimers.size();
    }

    /**
     * 是否包含计时器
     */
    public boolean hasTimers() {
        return !conditionTimers.isEmpty();
    }

    /**
     * 清理玩家数据
     */
    public void clearPlayer(UUID uuid) {
        for (ConditionTimer timer : conditionTimers) {
            timer.clearPlayer(uuid);
        }
    }

    public List<ConditionTimer> getConditionTimers() {
        return conditionTimers;
    }
}
