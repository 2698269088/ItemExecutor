package top.mcocet.itemexecutor.action;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

/**
 * 召唤实体动作：在指定位置召唤实体
 * 可以在玩家位置、玩家前方或指定坐标召唤
 */
public class SpawnEntityAction implements Action {

    public enum SpawnLocation {
        PLAYER_LOCATION,    // 玩家当前位置
        PLAYER_FRONT,       // 玩家前方
        CUSTOM_LOCATION     // 自定义坐标
    }

    private final EntityType entityType;
    private final SpawnLocation spawnLocation;
    private final Location customLocation;
    private final int count;

    public SpawnEntityAction(EntityType entityType) {
        this(entityType, SpawnLocation.PLAYER_LOCATION, null, 1);
    }

    public SpawnEntityAction(EntityType entityType, int count) {
        this(entityType, SpawnLocation.PLAYER_LOCATION, null, count);
    }

    public SpawnEntityAction(EntityType entityType, SpawnLocation spawnLocation) {
        this(entityType, spawnLocation, null, 1);
    }

    public SpawnEntityAction(EntityType entityType, Location customLocation) {
        this(entityType, SpawnLocation.CUSTOM_LOCATION, customLocation, 1);
    }

    public SpawnEntityAction(EntityType entityType, SpawnLocation spawnLocation, Location customLocation, int count) {
        this.entityType = entityType;
        this.spawnLocation = spawnLocation;
        this.customLocation = customLocation;
        this.count = count;
    }

    @Override
    public void execute(Player player) {
        if (player == null || entityType == null) {
            return;
        }
        Location spawnLoc = getSpawnLocation(player);
        if (spawnLoc == null) {
            return;
        }
        for (int i = 0; i < count; i++) {
            player.getWorld().spawnEntity(spawnLoc, entityType);
        }
    }

    private Location getSpawnLocation(Player player) {
        switch (spawnLocation) {
            case PLAYER_LOCATION:
                return player.getLocation();
            case PLAYER_FRONT:
                Location loc = player.getLocation();
                return loc.add(loc.getDirection().multiply(2));
            case CUSTOM_LOCATION:
                return customLocation;
            default:
                return player.getLocation();
        }
    }

    @Override
    public String getType() {
        return "SPAWN_ENTITY_" + entityType.name();
    }
}
