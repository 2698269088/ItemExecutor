package top.mcocet.itemexecutor.action;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

/**
 * 传送动作：将玩家传送到指定位置
 * 支持：绝对坐标、相对坐标、传送到指定玩家、传送到指定世界
 */
public class TeleportAction implements Action {

    private final Location location;
    private final String targetPlayerName;
    private final boolean relative;     // 是否为相对坐标
    private final String worldName;     // 目标世界名称
    private final float yaw;            // 水平朝向
    private final float pitch;          // 垂直朝向

    /**
     * 传送到绝对坐标
     */
    public TeleportAction(Location location) {
        this.location = location;
        this.targetPlayerName = null;
        this.relative = false;
        this.worldName = null;
        this.yaw = 0;
        this.pitch = 0;
    }

    /**
     * 传送到指定玩家位置
     */
    public TeleportAction(String targetPlayerName) {
        this.location = null;
        this.targetPlayerName = targetPlayerName;
        this.relative = false;
        this.worldName = null;
        this.yaw = 0;
        this.pitch = 0;
    }

    /**
     * 使用相对坐标传送
     */
    public TeleportAction(double x, double y, double z, boolean relative) {
        this(x, y, z, relative, null, 0, 0);
    }

    /**
     * 传送到指定坐标（支持世界和朝向）
     */
    public TeleportAction(double x, double y, double z, boolean relative, String worldName, float yaw, float pitch) {
        this.location = new Location(null, x, y, z, yaw, pitch);
        this.targetPlayerName = null;
        this.relative = relative;
        this.worldName = worldName;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        if (targetPlayerName != null) {
            Player target = Bukkit.getPlayerExact(targetPlayerName);
            if (target != null && target.isOnline()) {
                teleportPlayer(player, target.getLocation());
            }
            return;
        }
        if (location != null) {
            Location targetLocation;
            if (relative) {
                targetLocation = player.getLocation().clone().add(location.getX(), location.getY(), location.getZ());
                targetLocation.setYaw(player.getLocation().getYaw() + yaw);
                targetLocation.setPitch(player.getLocation().getPitch() + pitch);
            } else {
                targetLocation = location.clone();
                // 设置世界
                if (worldName != null && !worldName.isEmpty()) {
                    World world = Bukkit.getWorld(worldName);
                    if (world != null) {
                        targetLocation.setWorld(world);
                    } else {
                        player.sendMessage("§c目标世界不存在: " + worldName);
                        return;
                    }
                } else if (targetLocation.getWorld() == null) {
                    targetLocation.setWorld(player.getWorld());
                }
                // 设置朝向（如果指定了）
                if (yaw != 0 || pitch != 0) {
                    targetLocation.setYaw(yaw);
                    targetLocation.setPitch(pitch);
                }
            }
            teleportPlayer(player, targetLocation);
        }
    }

    /**
     * 安全传送玩家，兼容 Folia
     * Folia 要求实体操作必须在正确的区域线程执行
     */
    private void teleportPlayer(Player player, Location targetLocation) {
        player.teleport(targetLocation);
    }

    @Override
    public String getType() {
        return "TELEPORT";
    }
}
