package top.mcocet.itemexecutor.timer;

import org.bukkit.entity.Player;
import top.mcocet.itemexecutor.condition.Condition;

import java.util.*;

/**
 * 条件计时器：记录某个条件对某个玩家持续满足的时间
 * 当条件持续满足达到设定时间后，才认为该条件真正"触发"
 */
public class ConditionTimer {

    private final Condition condition;
    private final int requiredTicks;  // 需要持续满足的 tick 数

    // 记录每个玩家条件开始满足的时间（tick 计数）
    private final Map<UUID, Long> playerStartTick = new HashMap<>();
    // 记录每个玩家条件当前是否已触发
    private final Map<UUID, Boolean> playerTriggered = new HashMap<>();
    // 记录每个玩家上次检测时的满足状态
    private final Map<UUID, Boolean> playerLastState = new HashMap<>();

    // 全局 tick 计数器
    private long currentTick = 0;

    public ConditionTimer(Condition condition, int requiredTicks) {
        this.condition = condition;
        this.requiredTicks = requiredTicks;
    }

    /**
     * 更新全局 tick 计数
     */
    public void tick() {
        currentTick++;
    }

    /**
     * 检测条件是否已触发（考虑计时器）
     * 如果条件当前不满足，重置计时
     * 如果条件满足但时间不够，返回 false
     * 如果条件满足且时间足够，返回 true
     *
     * @param player 目标玩家
     * @return 条件是否已触发
     */
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
        UUID uuid = player.getUniqueId();
        boolean currentlyMet = condition.check(player);
        boolean lastState = playerLastState.getOrDefault(uuid, false);

        if (!currentlyMet) {
            // 条件不满足，重置计时
            playerStartTick.remove(uuid);
            playerTriggered.put(uuid, false);
            playerLastState.put(uuid, false);
            return false;
        }

        // 条件满足
        if (!lastState) {
            // 从"不满足"变为"满足"，开始计时
            playerStartTick.put(uuid, currentTick);
            playerTriggered.put(uuid, false);
        }

        playerLastState.put(uuid, true);

        // 检查是否已达到所需时间
        Long startTick = playerStartTick.get(uuid);
        if (startTick != null) {
            long elapsed = currentTick - startTick;
            if (elapsed >= requiredTicks) {
                playerTriggered.put(uuid, true);
                return true;
            }
        }

        return false;
    }

    /**
     * 检查条件是否已触发（不重置状态，仅查询）
     */
    public boolean isTriggered(Player player) {
        if (player == null) {
            return false;
        }
        return playerTriggered.getOrDefault(player.getUniqueId(), false);
    }

    /**
     * 获取条件已持续的 tick 数
     */
    public long getElapsedTicks(Player player) {
        if (player == null) {
            return 0;
        }
        Long startTick = playerStartTick.get(player.getUniqueId());
        if (startTick == null) {
            return 0;
        }
        return currentTick - startTick;
    }

    /**
     * 获取还需要多少 tick 才能触发
     */
    public long getRemainingTicks(Player player) {
        long elapsed = getElapsedTicks(player);
        return Math.max(0, requiredTicks - elapsed);
    }

    /**
     * 清理玩家数据（玩家退出时调用）
     */
    public void clearPlayer(UUID uuid) {
        playerStartTick.remove(uuid);
        playerTriggered.remove(uuid);
        playerLastState.remove(uuid);
    }

    public Condition getCondition() {
        return condition;
    }

    public int getRequiredTicks() {
        return requiredTicks;
    }
}
