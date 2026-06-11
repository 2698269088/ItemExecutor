package top.mcocet.itemexecutor.action;

import org.bukkit.entity.Player;

/**
 * 动作接口，所有可执行的操作都需要实现此接口
 * 当所有条件都满足时，会依次执行对应的所有动作
 */
public interface Action {

    /**
     * 对玩家执行此动作
     *
     * @param player 目标玩家
     */
    void execute(Player player);

    /**
     * 获取动作类型的标识
     *
     * @return 动作类型名称
     */
    String getType();
}
