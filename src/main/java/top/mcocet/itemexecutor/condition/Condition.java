package top.mcocet.itemexecutor.condition;

import org.bukkit.entity.Player;

/**
 * 条件接口，所有检测条件都需要实现此接口
 * 只有所有条件都满足时，对应的动作才会执行
 */
public interface Condition {

    /**
     * 检测玩家是否满足此条件
     *
     * @param player 待检测的玩家
     * @return 如果满足条件返回 true，否则返回 false
     */
    boolean check(Player player);

    /**
     * 获取条件类型的标识
     *
     * @return 条件类型名称
     */
    String getType();
}
