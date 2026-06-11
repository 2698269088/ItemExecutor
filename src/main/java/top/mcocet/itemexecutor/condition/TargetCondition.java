package top.mcocet.itemexecutor.condition;

import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

/**
 * 目标条件：检测玩家视线指向的目标
 * 例如：是否看向特定实体、是否看向方块、视线范围内是否有怪物等
 */
public class TargetCondition implements Condition {

    public enum TargetType {
        LOOKING_AT_PLAYER,      // 看向玩家
        LOOKING_AT_ENTITY,      // 看向实体
        LOOKING_AT_MOB,         // 看向怪物
        LOOKING_AT_BLOCK,       // 看向方块
        HAS_TARGET,             // 有目标（看向任何实体）
        TARGET_IN_RANGE,        // 目标在范围内
        TARGET_HEALTH           // 目标生命值
    }

    private final TargetType targetType;
    private final double range;         // 视线范围
    private final EntityType entityType; // 用于 LOOKING_AT_ENTITY 时指定类型

    public TargetCondition(TargetType targetType) {
        this(targetType, 5.0, null);
    }

    public TargetCondition(TargetType targetType, double range) {
        this(targetType, range, null);
    }

    public TargetCondition(TargetType targetType, double range, EntityType entityType) {
        this.targetType = targetType;
        this.range = range;
        this.entityType = entityType;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }

        switch (targetType) {
            case LOOKING_AT_PLAYER:
                return getTargetEntity(player, range, EntityType.PLAYER) != null;
            case LOOKING_AT_ENTITY:
                if (entityType != null) {
                    return getTargetEntity(player, range, entityType) != null;
                }
                return getTargetEntity(player, range, null) != null;
            case LOOKING_AT_MOB:
                return getTargetMob(player, range) != null;
            case LOOKING_AT_BLOCK:
                return player.getTargetBlockExact((int) range) != null;
            case HAS_TARGET:
                return getTargetEntity(player, range, null) != null;
            case TARGET_IN_RANGE:
                return getNearestEntity(player, range) != null;
            default:
                return false;
        }
    }

    /**
     * 获取玩家视线指向的实体
     */
    private Entity getTargetEntity(Player player, double range, EntityType type) {
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getLocation().getDirection(),
                range,
                entity -> entity != player && (type == null || entity.getType() == type)
        );
        return result != null ? result.getHitEntity() : null;
    }

    /**
     * 获取玩家视线指向的怪物
     */
    private LivingEntity getTargetMob(Player player, double range) {
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getLocation().getDirection(),
                range,
                entity -> entity != player && entity instanceof LivingEntity && !(entity instanceof Player)
        );
        return result != null && result.getHitEntity() instanceof LivingEntity
                ? (LivingEntity) result.getHitEntity() : null;
    }

    /**
     * 获取玩家附近的最近实体
     */
    private Entity getNearestEntity(Player player, double range) {
        Entity nearest = null;
        double nearestDist = range;
        for (Entity entity : player.getNearbyEntities(range, range, range)) {
            if (entity != player) {
                double dist = entity.getLocation().distance(player.getLocation());
                if (dist < nearestDist) {
                    nearestDist = dist;
                    nearest = entity;
                }
            }
        }
        return nearest;
    }

    @Override
    public String getType() {
        if (entityType != null) {
            return "TARGET_" + targetType.name() + "_" + entityType.name();
        }
        return "TARGET_" + targetType.name();
    }

    public TargetType getTargetType() {
        return targetType;
    }
}
