package top.mcocet.itemexecutor.condition;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import top.mcocet.itemexecutor.listener.PacketInteractListener;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 交互条件：检测玩家的交互行为
 * 优先使用 ProtocolLib 数据包监听（如果可用），否则回退到 Bukkit 事件
 * 参考 TrMenu 的 NMS 数据包监听方式实现
 */
public class InteractCondition implements Condition, Listener {

    public enum InteractType {
        LEFT_CLICK_BLOCK,       // 左键点击方块
        RIGHT_CLICK_BLOCK,      // 右键点击方块
        LEFT_CLICK_AIR,         // 左键点击空气
        RIGHT_CLICK_AIR,        // 右键点击空气
        LEFT_CLICK,             // 左键点击（方块或空气）
        RIGHT_CLICK,            // 右键点击（方块或空气）
        PHYSICAL,               // 物理交互（踩压力板等）
        CLICK_ANY,              // 任何点击
        USE_ITEM,               // 使用物品
        USE_SPECIFIC_ITEM       // 使用特定物品
    }

    private final InteractType interactType;
    private final Material itemMaterial;    // 用于 USE_SPECIFIC_ITEM
    private final Material blockMaterial;   // 用于点击特定方块

    // 运行时状态（Bukkit 事件回退用）
    private static final Map<UUID, InteractRecord> lastInteract = new HashMap<>();
    private static final long INTERACT_MEMORY_MS = 500;

    // 是否使用数据包监听
    private static boolean usePacketListener = false;

    public InteractCondition(InteractType interactType) {
        this(interactType, null, null);
    }

    public InteractCondition(InteractType interactType, Material itemMaterial) {
        this(interactType, itemMaterial, null);
    }

    public InteractCondition(InteractType interactType, Material itemMaterial, Material blockMaterial) {
        this.interactType = interactType;
        this.itemMaterial = itemMaterial;
        this.blockMaterial = blockMaterial;
    }

    /**
     * 设置是否使用 ProtocolLib 数据包监听
     */
    public static void setUsePacketListener(boolean use) {
        usePacketListener = use;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }

        // 优先使用 ProtocolLib 数据包监听
        if (usePacketListener) {
            return checkWithPacketListener(player);
        }

        // 回退到 Bukkit 事件
        return checkWithBukkitEvent(player);
    }

    /**
     * 使用 ProtocolLib 数据包监听检查
     */
    private boolean checkWithPacketListener(Player player) {
        PacketInteractListener.InteractRecord record = PacketInteractListener.getLastInteract(player);
        if (record == null) {
            return false;
        }

        // 转换 PacketInteractListener 的 ClickType 到我们的逻辑
        PacketInteractListener.ClickType packetClickType = record.clickType;

        switch (interactType) {
            case LEFT_CLICK_BLOCK:
                return packetClickType == PacketInteractListener.ClickType.LEFT_CLICK_BLOCK;
            case RIGHT_CLICK_BLOCK:
                return packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_BLOCK;
            case LEFT_CLICK_AIR:
                return packetClickType == PacketInteractListener.ClickType.LEFT_CLICK_AIR;
            case RIGHT_CLICK_AIR:
                return packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_AIR;
            case LEFT_CLICK:
                return packetClickType == PacketInteractListener.ClickType.LEFT_CLICK_BLOCK
                        || packetClickType == PacketInteractListener.ClickType.LEFT_CLICK_AIR;
            case RIGHT_CLICK:
                return packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_BLOCK
                        || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_AIR
                        || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_ENTITY;
            case CLICK_ANY:
                return true;
            case USE_ITEM:
                return packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_AIR
                        || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_BLOCK
                        || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_ENTITY;
            case USE_SPECIFIC_ITEM:
                if (itemMaterial == null) {
                    return packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_AIR
                            || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_BLOCK
                            || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_ENTITY;
                }
                return (packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_AIR
                        || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_BLOCK
                        || packetClickType == PacketInteractListener.ClickType.RIGHT_CLICK_ENTITY)
                        && record.itemMaterial == itemMaterial;
            case PHYSICAL:
                // 数据包监听不支持物理交互，回退到 Bukkit 事件
                return checkWithBukkitEvent(player);
            default:
                return false;
        }
    }

    /**
     * 使用 Bukkit 事件检查（回退方案）
     */
    private boolean checkWithBukkitEvent(Player player) {
        UUID uuid = player.getUniqueId();
        InteractRecord record = lastInteract.get(uuid);

        if (record == null || System.currentTimeMillis() - record.time > INTERACT_MEMORY_MS) {
            return false;
        }

        switch (interactType) {
            case LEFT_CLICK_BLOCK:
                return record.action == Action.LEFT_CLICK_BLOCK;
            case RIGHT_CLICK_BLOCK:
                return record.action == Action.RIGHT_CLICK_BLOCK;
            case LEFT_CLICK_AIR:
                return record.action == Action.LEFT_CLICK_AIR;
            case RIGHT_CLICK_AIR:
                return record.action == Action.RIGHT_CLICK_AIR;
            case LEFT_CLICK:
                return record.action == Action.LEFT_CLICK_BLOCK || record.action == Action.LEFT_CLICK_AIR;
            case RIGHT_CLICK:
                return record.action == Action.RIGHT_CLICK_BLOCK || record.action == Action.RIGHT_CLICK_AIR;
            case PHYSICAL:
                return record.action == Action.PHYSICAL;
            case CLICK_ANY:
                return record.action == Action.LEFT_CLICK_BLOCK || record.action == Action.RIGHT_CLICK_BLOCK
                        || record.action == Action.LEFT_CLICK_AIR || record.action == Action.RIGHT_CLICK_AIR;
            case USE_ITEM:
                return record.action == Action.RIGHT_CLICK_AIR || record.action == Action.RIGHT_CLICK_BLOCK;
            case USE_SPECIFIC_ITEM:
                if (itemMaterial == null) {
                    return record.action == Action.RIGHT_CLICK_AIR || record.action == Action.RIGHT_CLICK_BLOCK;
                }
                return (record.action == Action.RIGHT_CLICK_AIR || record.action == Action.RIGHT_CLICK_BLOCK)
                        && record.itemMaterial == itemMaterial;
            default:
                return false;
        }
    }

    @Override
    public String getType() {
        String type = "INTERACT_" + interactType.name();
        if (itemMaterial != null) {
            type += "_" + itemMaterial.name();
        }
        if (blockMaterial != null) {
            type += "_ON_" + blockMaterial.name();
        }
        return type;
    }

    public InteractType getInteractType() {
        return interactType;
    }

    // ===== Bukkit 事件监听（回退方案） =====

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // 如果使用了 ProtocolLib，Bukkit 事件只用于 PHYSICAL 类型
        if (usePacketListener) {
            // 只记录物理交互，其他类型由 ProtocolLib 处理
            if (event.getAction() != Action.PHYSICAL) {
                return;
            }
        }

        // 1.9+ 过滤副手事件，避免双发
        if (event.getHand() != null && event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        Action action = event.getAction();
        Material itemMat = event.getItem() != null ? event.getItem().getType() : null;
        Block clickedBlock = event.getClickedBlock();
        Material blockMat = clickedBlock != null ? clickedBlock.getType() : null;

        lastInteract.put(uuid, new InteractRecord(action, itemMat, blockMat, System.currentTimeMillis()));
    }

    /**
     * 清理玩家的交互记录
     */
    public static void clearPlayerRecord(UUID uuid) {
        lastInteract.remove(uuid);
        PacketInteractListener.clearPlayerRecord(uuid);
    }

    private static class InteractRecord {
        final Action action;
        final Material itemMaterial;
        final Material blockMaterial;
        final long time;

        InteractRecord(Action action, Material itemMaterial, Material blockMaterial, long time) {
            this.action = action;
            this.itemMaterial = itemMaterial;
            this.blockMaterial = blockMaterial;
            this.time = time;
        }
    }
}
