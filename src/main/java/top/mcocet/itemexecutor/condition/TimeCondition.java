package top.mcocet.itemexecutor.condition;

import org.bukkit.World;
import org.bukkit.entity.Player;

/**
 * 时间条件：检测游戏时间、天气等
 */
public class TimeCondition implements Condition {

    public enum TimeType {
        DAY,            // 白天 (0-12000)
        NIGHT,          // 夜晚 (12000-24000)
        DAWN,           // 黎明 (0-1000)
        DUSK,           // 黄昏 (11000-13000)
        NOON,           // 正午 (5500-6500)
        MIDNIGHT,       // 午夜 (17500-18500)
        TIME_RANGE,     // 指定时间范围
        WEATHER_CLEAR,  // 晴天
        WEATHER_RAIN,   // 雨天
        WEATHER_STORM,  // 雷暴
        WEATHER_THUNDER // 打雷
    }

    private final TimeType timeType;
    private final long minTime;     // 用于 TIME_RANGE
    private final long maxTime;     // 用于 TIME_RANGE

    public TimeCondition(TimeType timeType) {
        this(timeType, 0, 0);
    }

    public TimeCondition(TimeType timeType, long minTime, long maxTime) {
        this.timeType = timeType;
        this.minTime = minTime;
        this.maxTime = maxTime;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
        World world = player.getWorld();
        long time = world.getTime();

        switch (timeType) {
            case DAY:
                return time >= 0 && time < 12000;
            case NIGHT:
                return time >= 12000 && time < 24000;
            case DAWN:
                return time >= 0 && time < 1000;
            case DUSK:
                return time >= 11000 && time < 13000;
            case NOON:
                return time >= 5500 && time < 6500;
            case MIDNIGHT:
                return time >= 17500 && time < 18500;
            case TIME_RANGE:
                return time >= minTime && time <= maxTime;
            case WEATHER_CLEAR:
                return !world.hasStorm() && !world.isThundering();
            case WEATHER_RAIN:
                return world.hasStorm() && !world.isThundering();
            case WEATHER_STORM:
                return world.hasStorm() && world.isThundering();
            case WEATHER_THUNDER:
                return world.isThundering();
            default:
                return false;
        }
    }

    @Override
    public String getType() {
        return "TIME_" + timeType.name();
    }

    public TimeType getTimeType() {
        return timeType;
    }
}
