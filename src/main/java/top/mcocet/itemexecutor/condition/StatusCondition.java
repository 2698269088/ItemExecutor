package top.mcocet.itemexecutor.condition;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

/**
 * 状态检测条件：检测玩家的各种状态
 * 例如：生命值、饥饿值、经验等级、药水效果、是否在特定世界等
 */
public class StatusCondition implements Condition {

    public enum StatusType {
        HEALTH,         // 生命值
        HUNGER,         // 饥饿值
        EXPERIENCE,     // 经验等级
        POTION_EFFECT,  // 药水效果
        WORLD,          // 所在世界
        PERMISSION,     // 权限
        GAME_MODE       // 游戏模式
    }

    public enum CompareType {
        EQUAL,          // 等于
        GREATER,        // 大于
        LESS,           // 小于
        GREATER_EQUAL,  // 大于等于
        LESS_EQUAL,     // 小于等于
        NOT_EQUAL       // 不等于
    }

    private final StatusType statusType;
    private final CompareType compareType;
    private final double value;             // 用于数值比较
    private final String stringValue;       // 用于字符串比较（世界名、权限名等）
    private final PotionEffectType potionType; // 用于药水效果检测

    // 数值型状态构造器
    public StatusCondition(StatusType statusType, CompareType compareType, double value) {
        this.statusType = statusType;
        this.compareType = compareType;
        this.value = value;
        this.stringValue = null;
        this.potionType = null;
    }

    // 字符串型状态构造器（世界、权限、游戏模式）
    public StatusCondition(StatusType statusType, String stringValue) {
        this.statusType = statusType;
        this.compareType = CompareType.EQUAL;
        this.value = 0;
        this.stringValue = stringValue;
        this.potionType = null;
    }

    // 药水效果构造器
    public StatusCondition(PotionEffectType potionType) {
        this.statusType = StatusType.POTION_EFFECT;
        this.compareType = CompareType.EQUAL;
        this.value = 0;
        this.stringValue = null;
        this.potionType = potionType;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
        switch (statusType) {
            case HEALTH:
                return compare(player.getHealth(), value);
            case HUNGER:
                return compare(player.getFoodLevel(), value);
            case EXPERIENCE:
                return compare(player.getLevel(), value);
            case POTION_EFFECT:
                return player.hasPotionEffect(potionType);
            case WORLD:
                return player.getWorld().getName().equalsIgnoreCase(stringValue);
            case PERMISSION:
                return player.hasPermission(stringValue);
            case GAME_MODE:
                return player.getGameMode().name().equalsIgnoreCase(stringValue);
            default:
                return false;
        }
    }

    private boolean compare(double actual, double expected) {
        switch (compareType) {
            case EQUAL:
                return actual == expected;
            case GREATER:
                return actual > expected;
            case LESS:
                return actual < expected;
            case GREATER_EQUAL:
                return actual >= expected;
            case LESS_EQUAL:
                return actual <= expected;
            case NOT_EQUAL:
                return actual != expected;
            default:
                return false;
        }
    }

    @Override
    public String getType() {
        return "STATUS_" + statusType.name();
    }

    public StatusType getStatusType() {
        return statusType;
    }
}
