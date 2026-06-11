package top.mcocet.itemexecutor.action;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * 执行命令动作：以玩家或控制台身份执行命令
 * 支持多种占位符：{player}, {world}, {x}, {y}, {z}, {yaw}, {pitch}, {health}, {hunger}, {level}
 */
public class CommandAction implements Action {

    public enum ExecutorType {
        PLAYER,     // 以玩家身份执行
        CONSOLE     // 以控制台身份执行
    }

    private final String command;
    private final ExecutorType executorType;

    public CommandAction(String command) {
        this(command, ExecutorType.CONSOLE);
    }

    public CommandAction(String command, ExecutorType executorType) {
        this.command = command;
        this.executorType = executorType;
    }

    @Override
    public void execute(Player player) {
        if (command == null || command.isEmpty()) {
            return;
        }
        String parsedCommand = parsePlaceholders(command, player);
        if (executorType == ExecutorType.PLAYER && player != null) {
            player.performCommand(parsedCommand);
        } else {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsedCommand);
        }
    }

    /**
     * 解析命令中的占位符
     *
     * @param command 原始命令
     * @param player  目标玩家
     * @return 解析后的命令
     */
    private String parsePlaceholders(String command, Player player) {
        if (player == null) {
            return command.replace("%player%", "");
        }
        Location loc = player.getLocation();
        String result = command;

        // 玩家基本信息
        result = result.replace("%player%", player.getName());
        result = result.replace("{player}", player.getName());
        result = result.replace("{displayname}", player.getDisplayName());
        result = result.replace("{uuid}", player.getUniqueId().toString());

        // 位置信息
        result = result.replace("{world}", player.getWorld().getName());
        result = result.replace("{x}", String.valueOf(loc.getBlockX()));
        result = result.replace("{y}", String.valueOf(loc.getBlockY()));
        result = result.replace("{z}", String.valueOf(loc.getBlockZ()));
        result = result.replace("{yaw}", String.format("%.2f", loc.getYaw()));
        result = result.replace("{pitch}", String.format("%.2f", loc.getPitch()));
        result = result.replace("{x_precise}", String.format("%.2f", loc.getX()));
        result = result.replace("{y_precise}", String.format("%.2f", loc.getY()));
        result = result.replace("{z_precise}", String.format("%.2f", loc.getZ()));

        // 状态信息
        result = result.replace("{health}", String.valueOf((int) player.getHealth()));
        result = result.replace("{maxhealth}", String.valueOf((int) player.getMaxHealth()));
        result = result.replace("{hunger}", String.valueOf(player.getFoodLevel()));
        result = result.replace("{level}", String.valueOf(player.getLevel()));
        result = result.replace("{exp}", String.valueOf((int) player.getExp()));
        result = result.replace("{gamemode}", player.getGameMode().name());

        // IP 信息（如果在线）
        if (player.getAddress() != null) {
            result = result.replace("{ip}", player.getAddress().getAddress().getHostAddress());
        }

        return result;
    }

    @Override
    public String getType() {
        return "COMMAND";
    }
}
