package top.mcocet.itemexecutor.condition;

import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

/**
 * 位置条件：检测玩家的位置信息
 * 例如：坐标范围、高度、生物群系、是否在特定区域内等
 */
public class LocationCondition implements Condition {

    public enum LocationType {
        COORDINATE,     // 坐标范围
        HEIGHT,         // 高度（Y轴）
        BIOME,          // 生物群系
        WORLD_BORDER,   // 世界边界内/外
        IN_WATER,       // 在水中
        IN_LAVA,        // 在岩浆中
        ON_GROUND,      // 在地面上
        IN_CAVE,        // 在洞穴中（简单判断：上方有方块且光照低）
        IN_NETHER,      // 在下界
        IN_END          // 在末地
    }

    public enum CompareType {
        EQUAL, GREATER, LESS, GREATER_EQUAL, LESS_EQUAL, NOT_EQUAL,
        WITHIN,         // 在范围内
        OUTSIDE         // 在范围外
    }

    private final LocationType locationType;
    private final CompareType compareType;
    private final double value;         // 用于数值比较
    private final double value2;        // 用于范围比较（如Y轴范围）
    private final String stringValue;   // 用于字符串比较（生物群系名等）
    private final Location center;      // 用于坐标范围检测
    private final double radius;        // 用于坐标范围检测

    // 高度/数值型构造器
    public LocationCondition(LocationType locationType, CompareType compareType, double value) {
        this.locationType = locationType;
        this.compareType = compareType;
        this.value = value;
        this.value2 = 0;
        this.stringValue = null;
        this.center = null;
        this.radius = 0;
    }

    // 范围型构造器（高度范围）
    public LocationCondition(LocationType locationType, double min, double max) {
        this.locationType = locationType;
        this.compareType = CompareType.WITHIN;
        this.value = min;
        this.value2 = max;
        this.stringValue = null;
        this.center = null;
        this.radius = 0;
    }

    // 字符串型构造器（生物群系）
    public LocationCondition(LocationType locationType, String stringValue) {
        this.locationType = locationType;
        this.compareType = CompareType.EQUAL;
        this.value = 0;
        this.value2 = 0;
        this.stringValue = stringValue;
        this.center = null;
        this.radius = 0;
    }

    // 单参数构造器（用于布尔型位置条件：在水中、在岩浆中等）
    public LocationCondition(LocationType locationType) {
        this.locationType = locationType;
        this.compareType = CompareType.EQUAL;
        this.value = 0;
        this.value2 = 0;
        this.stringValue = null;
        this.center = null;
        this.radius = 0;
    }

    // 坐标范围构造器
    public LocationCondition(Location center, double radius, boolean within) {
        this.locationType = LocationType.COORDINATE;
        this.compareType = within ? CompareType.WITHIN : CompareType.OUTSIDE;
        this.value = 0;
        this.value2 = 0;
        this.stringValue = null;
        this.center = center;
        this.radius = radius;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
        Location loc = player.getLocation();

        switch (locationType) {
            case COORDINATE:
                if (center == null) return false;
                double distance = loc.distance(center);
                return compareType == CompareType.WITHIN ? distance <= radius : distance > radius;
            case HEIGHT:
                return compare(loc.getY(), value);
            case BIOME:
                if (stringValue == null) return false;
                try {
                    Biome targetBiome = Biome.valueOf(stringValue.toUpperCase());
                    return loc.getBlock().getBiome() == targetBiome;
                } catch (IllegalArgumentException e) {
                    return false;
                }
            case WORLD_BORDER:
                if (player.getWorld().getWorldBorder() == null) return false;
                double borderSize = player.getWorld().getWorldBorder().getSize() / 2;
                Location borderCenter = player.getWorld().getWorldBorder().getCenter();
                double distToBorder = Math.abs(loc.getX() - borderCenter.getX()) > Math.abs(loc.getZ() - borderCenter.getZ())
                        ? Math.abs(loc.getX() - borderCenter.getX()) : Math.abs(loc.getZ() - borderCenter.getZ());
                return compareType == CompareType.WITHIN ? distToBorder <= borderSize : distToBorder > borderSize;
            case IN_WATER:
                return loc.getBlock().getType().name().contains("WATER");
            case IN_LAVA:
                return loc.getBlock().getType().name().contains("LAVA");
            case ON_GROUND:
                return player.isOnGround();
            case IN_CAVE:
                return loc.getBlockY() < 60 && loc.getBlock().getLightLevel() < 8;
            case IN_NETHER:
                return loc.getWorld().getName().toLowerCase().contains("nether");
            case IN_END:
                return loc.getWorld().getName().toLowerCase().contains("end");
            default:
                return false;
        }
    }

    private boolean compare(double actual, double expected) {
        switch (compareType) {
            case EQUAL: return actual == expected;
            case GREATER: return actual > expected;
            case LESS: return actual < expected;
            case GREATER_EQUAL: return actual >= expected;
            case LESS_EQUAL: return actual <= expected;
            case NOT_EQUAL: return actual != expected;
            case WITHIN: return actual >= value && actual <= value2;
            case OUTSIDE: return actual < value || actual > value2;
            default: return false;
        }
    }

    @Override
    public String getType() {
        return "LOCATION_" + locationType.name();
    }

    public LocationType getLocationType() {
        return locationType;
    }
}
