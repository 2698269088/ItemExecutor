package top.mcocet.itemexecutor.condition;

import org.bukkit.entity.Player;

/**
 * 行为检测条件：检测玩家当前的行为状态
 * 例如：奔跑、跳跃、游泳、潜行、飞行等
 */
public class BehaviorCondition implements Condition {

    public enum BehaviorType {
        SPRINTING,      // 奔跑
        JUMPING,        // 跳跃
        SWIMMING,       // 游泳
        SNEAKING,       // 潜行
        FLYING,         // 飞行
        GLIDING,        // 滑翔（鞘翅）
        RIDING,         // 骑乘
        SLEEPING        // 睡觉
    }

    private final BehaviorType behaviorType;

    public BehaviorCondition(BehaviorType behaviorType) {
        this.behaviorType = behaviorType;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
        switch (behaviorType) {
            case SPRINTING:
                return player.isSprinting();
            case JUMPING:
                // Bukkit 没有直接的 isJumping 方法，通过检测是否在地面且向上运动来近似判断
                return !player.isOnGround() && player.getVelocity().getY() > 0;
            case SWIMMING:
                return player.isSwimming();
            case SNEAKING:
                return player.isSneaking();
            case FLYING:
                return player.isFlying();
            case GLIDING:
                return player.isGliding();
            case RIDING:
                return player.isInsideVehicle();
            case SLEEPING:
                return player.isSleeping();
            default:
                return false;
        }
    }

    @Override
    public String getType() {
        return "BEHAVIOR_" + behaviorType.name();
    }

    public BehaviorType getBehaviorType() {
        return behaviorType;
    }
}
