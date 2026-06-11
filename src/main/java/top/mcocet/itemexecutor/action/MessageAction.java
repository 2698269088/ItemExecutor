package top.mcocet.itemexecutor.action;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * 发送消息动作：给玩家发送聊天消息、标题、副标题或动作栏消息
 * 支持多种占位符：{player}, {world}, {x}, {y}, {z}, {health}, {hunger}, {level}
 */
public class MessageAction implements Action {

    public enum MessageType {
        CHAT,       // 聊天消息
        TITLE,      // 标题
        SUBTITLE,   // 副标题
        ACTION_BAR, // 动作栏
        BROADCAST   // 广播给所有玩家
    }

    private final String message;
    private final MessageType messageType;
    private final int fadeIn;     // 标题淡入时间（tick）
    private final int stay;       // 标题停留时间（tick）
    private final int fadeOut;    // 标题淡出时间（tick）

    public MessageAction(String message) {
        this(message, MessageType.CHAT, 10, 70, 20);
    }

    public MessageAction(String message, MessageType messageType) {
        this(message, messageType, 10, 70, 20);
    }

    public MessageAction(String message, MessageType messageType, int fadeIn, int stay, int fadeOut) {
        this.message = message;
        this.messageType = messageType;
        this.fadeIn = fadeIn;
        this.stay = stay;
        this.fadeOut = fadeOut;
    }

    @Override
    public void execute(Player player) {
        if (message == null || message.isEmpty()) {
            return;
        }
        String parsedMessage = parsePlaceholders(message, player);
        String coloredMessage = ChatColor.translateAlternateColorCodes('&', parsedMessage);

        switch (messageType) {
            case CHAT:
                if (player != null) {
                    player.sendMessage(coloredMessage);
                }
                break;
            case TITLE:
                if (player != null) {
                    player.sendTitle(coloredMessage, null, fadeIn, stay, fadeOut);
                }
                break;
            case SUBTITLE:
                if (player != null) {
                    player.sendTitle(null, coloredMessage, fadeIn, stay, fadeOut);
                }
                break;
            case ACTION_BAR:
                if (player != null) {
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(coloredMessage));
                }
                break;
            case BROADCAST:
                org.bukkit.Bukkit.broadcastMessage(coloredMessage);
                break;
        }
    }

    /**
     * 解析消息中的占位符
     */
    private String parsePlaceholders(String message, Player player) {
        if (player == null) {
            return message.replace("%player%", "").replace("{player}", "");
        }
        Location loc = player.getLocation();
        String result = message;

        // 玩家基本信息
        result = result.replace("%player%", player.getName());
        result = result.replace("{player}", player.getName());
        result = result.replace("{displayname}", player.getDisplayName());

        // 位置信息
        result = result.replace("{world}", player.getWorld().getName());
        result = result.replace("{x}", String.valueOf(loc.getBlockX()));
        result = result.replace("{y}", String.valueOf(loc.getBlockY()));
        result = result.replace("{z}", String.valueOf(loc.getBlockZ()));

        // 状态信息
        result = result.replace("{health}", String.valueOf((int) player.getHealth()));
        result = result.replace("{maxhealth}", String.valueOf((int) player.getMaxHealth()));
        result = result.replace("{hunger}", String.valueOf(player.getFoodLevel()));
        result = result.replace("{level}", String.valueOf(player.getLevel()));
        result = result.replace("{gamemode}", player.getGameMode().name());

        return result;
    }

    @Override
    public String getType() {
        return "MESSAGE_" + messageType.name();
    }
}
