package top.mcocet.itemexecutor.meta;

import org.bukkit.entity.Player;

/**
 * 指令元接口
 * 每个指令元代表一个独立的行为单元，可以是一个条件检测或一个动作执行
 * 指令元是插件中最小的可复用单元
 */
public interface InstructionMeta {

    /**
     * 获取指令元的唯一标识
     *
     * @return 指令元ID
     */
    String getMetaId();

    /**
     * 获取指令元的类型
     *
     * @return 类型名称
     */
    String getMetaType();

    /**
     * 获取指令元的描述
     *
     * @return 描述信息
     */
    String getDescription();

    /**
     * 检查指令元是否被禁用
     *
     * @return 如果被禁用返回 true
     */
    boolean isDisabled();

    /**
     * 设置指令元的禁用状态
     *
     * @param disabled 是否禁用
     */
    void setDisabled(boolean disabled);
}
