package top.mcocet.itemexecutor.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 数据包级别的交互监听器
 * 参考 TrMenu 的 NMS 数据包监听方式，使用 ProtocolLib 实现
 * 直接监听客户端发送的交互数据包，更可靠地检测左右键点击
 */
public class PacketInteractListener {

    private final JavaPlugin plugin;
    private ProtocolManager protocolManager;
    private PacketAdapter packetAdapter;

    // 运行时状态
    private static final Map<UUID, InteractRecord> lastInteract = new HashMap<>();
    private static final long INTERACT_MEMORY_MS = 500;

    public PacketInteractListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 注册数据包监听
     */
    public void register() {
        if (!isProtocolLibAvailable()) {
            plugin.getLogger().warning("ProtocolLib 未找到，使用 Bukkit 事件监听交互");
            return;
        }

        protocolManager = ProtocolLibrary.getProtocolManager();

        packetAdapter = new PacketAdapter(plugin, ListenerPriority.MONITOR,
                PacketType.Play.Client.ARM_ANIMATION,
                PacketType.Play.Client.BLOCK_DIG,
                PacketType.Play.Client.USE_ENTITY,
                PacketType.Play.Client.BLOCK_PLACE,
                PacketType.Play.Client.USE_ITEM) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                if (event.isCancelled()) {
                    return;
                }

                Player player = event.getPlayer();
                if (player == null) {
                    return;
                }

                PacketContainer packet = event.getPacket();
                PacketType type = event.getPacketType();

                // ARM_ANIMATION: 手臂摆动（左键点击）
                if (type == PacketType.Play.Client.ARM_ANIMATION) {
                    // 1.9+ 有 Hand 字段，需要检查是否是主手
                    if (packet.getHands().size() > 0) {
                        // 1.9+ 版本
                        if (packet.getHands().read(0) != null) {
                            // 0 = MAIN_HAND, 1 = OFF_HAND
                            int hand = packet.getHands().read(0).ordinal();
                            if (hand != 0) {
                                return; // 忽略副手
                            }
                        }
                    }
                    recordInteract(player, ClickType.LEFT_CLICK_AIR, null, null);
                }
                // BLOCK_DIG: 方块破坏相关（左键点击方块/开始破坏/停止破坏）
                else if (type == PacketType.Play.Client.BLOCK_DIG) {
                    // status: 0 = START_DESTROY_BLOCK, 1 = ABORT_DESTROY_BLOCK, 2 = STOP_DESTROY_BLOCK, 3 = DROP_ALL_ITEMS, 4 = DROP_ITEM, 5 = RELEASE_USE_ITEM
                    int status = packet.getIntegers().read(0);
                    if (status == 0 || status == 1 || status == 2) {
                        // 获取点击的方块位置
                        Vector blockPos = null;
                        if (packet.getBlockPositionModifier().size() > 0 && packet.getBlockPositionModifier().read(0) != null) {
                            blockPos = packet.getBlockPositionModifier().read(0).toVector();
                        }

                        Block clickedBlock = null;
                        if (blockPos != null && player.getWorld() != null) {
                            clickedBlock = player.getWorld().getBlockAt(blockPos.getBlockX(), blockPos.getBlockY(), blockPos.getBlockZ());
                        }

                        Material blockMat = clickedBlock != null ? clickedBlock.getType() : null;
                        recordInteract(player, ClickType.LEFT_CLICK_BLOCK, null, blockMat);
                    }
                }
                // BLOCK_PLACE: 右键放置方块/使用物品
                else if (type == PacketType.Play.Client.BLOCK_PLACE) {
                    // 1.9+ 有 Hand 字段
                    if (packet.getHands().size() > 0) {
                        if (packet.getHands().read(0) != null) {
                            int hand = packet.getHands().read(0).ordinal();
                            if (hand != 0) {
                                return; // 忽略副手
                            }
                        }
                    }

                    // 获取手持物品
                    Material itemMat = player.getInventory().getItemInMainHand().getType();
                    if (itemMat == Material.AIR) {
                        itemMat = null;
                    }

                    // 尝试获取点击的方块
                    Block clickedBlock = null;
                    if (packet.getBlockPositionModifier().size() > 0 && packet.getBlockPositionModifier().read(0) != null) {
                        Vector blockPos = packet.getBlockPositionModifier().read(0).toVector();
                        clickedBlock = player.getWorld().getBlockAt(blockPos.getBlockX(), blockPos.getBlockY(), blockPos.getBlockZ());
                    }

                    Material blockMat = clickedBlock != null ? clickedBlock.getType() : null;

                    // 判断是点击方块还是空气
                    if (clickedBlock != null && clickedBlock.getType() != Material.AIR) {
                        recordInteract(player, ClickType.RIGHT_CLICK_BLOCK, itemMat, blockMat);
                    } else {
                        recordInteract(player, ClickType.RIGHT_CLICK_AIR, itemMat, null);
                    }
                }
                // USE_ENTITY: 右键点击实体
                else if (type == PacketType.Play.Client.USE_ENTITY) {
                    Material itemMat = player.getInventory().getItemInMainHand().getType();
                    if (itemMat == Material.AIR) {
                        itemMat = null;
                    }
                    recordInteract(player, ClickType.RIGHT_CLICK_ENTITY, itemMat, null);
                }
                // USE_ITEM: 右键使用物品（1.9+ 右键空气时发送此包）
                else if (type == PacketType.Play.Client.USE_ITEM) {
                    // 1.9+ 有 Hand 字段
                    if (packet.getHands().size() > 0) {
                        if (packet.getHands().read(0) != null) {
                            int hand = packet.getHands().read(0).ordinal();
                            if (hand != 0) {
                                return; // 忽略副手
                            }
                        }
                    }

                    Material itemMat = player.getInventory().getItemInMainHand().getType();
                    if (itemMat == Material.AIR) {
                        itemMat = null;
                    }
                    recordInteract(player, ClickType.RIGHT_CLICK_AIR, itemMat, null);
                }
            }
        };

        protocolManager.addPacketListener(packetAdapter);
        plugin.getLogger().info("已注册 ProtocolLib 数据包交互监听");
    }

    /**
     * 注销数据包监听
     */
    public void unregister() {
        if (protocolManager != null && packetAdapter != null) {
            protocolManager.removePacketListener(packetAdapter);
        }
    }

    /**
     * 记录玩家交互
     */
    private void recordInteract(Player player, ClickType clickType, Material itemMaterial, Material blockMaterial) {
        lastInteract.put(player.getUniqueId(), new InteractRecord(clickType, itemMaterial, blockMaterial, System.currentTimeMillis()));
    }

    /**
     * 检查玩家最近是否有指定类型的交互
     */
    public static boolean checkInteract(Player player, ClickType clickType) {
        if (player == null) {
            return false;
        }
        InteractRecord record = lastInteract.get(player.getUniqueId());
        if (record == null || System.currentTimeMillis() - record.time > INTERACT_MEMORY_MS) {
            return false;
        }

        switch (clickType) {
            case LEFT_CLICK:
                return record.clickType == ClickType.LEFT_CLICK_BLOCK || record.clickType == ClickType.LEFT_CLICK_AIR;
            case RIGHT_CLICK:
                return record.clickType == ClickType.RIGHT_CLICK_BLOCK || record.clickType == ClickType.RIGHT_CLICK_AIR || record.clickType == ClickType.RIGHT_CLICK_ENTITY;
            case LEFT_CLICK_BLOCK:
                return record.clickType == ClickType.LEFT_CLICK_BLOCK;
            case RIGHT_CLICK_BLOCK:
                return record.clickType == ClickType.RIGHT_CLICK_BLOCK;
            case LEFT_CLICK_AIR:
                return record.clickType == ClickType.LEFT_CLICK_AIR;
            case RIGHT_CLICK_AIR:
                return record.clickType == ClickType.RIGHT_CLICK_AIR;
            case CLICK_ANY:
                return true;
            case USE_ITEM:
                return record.clickType == ClickType.RIGHT_CLICK_AIR || record.clickType == ClickType.RIGHT_CLICK_BLOCK || record.clickType == ClickType.RIGHT_CLICK_ENTITY;
            default:
                return record.clickType == clickType;
        }
    }

    /**
     * 检查玩家最近是否使用特定物品交互
     */
    public static boolean checkInteractWithItem(Player player, ClickType clickType, Material itemMaterial) {
        if (player == null || itemMaterial == null) {
            return false;
        }
        InteractRecord record = lastInteract.get(player.getUniqueId());
        if (record == null || System.currentTimeMillis() - record.time > INTERACT_MEMORY_MS) {
            return false;
        }

        if (record.itemMaterial != itemMaterial) {
            return false;
        }

        return checkInteract(player, clickType);
    }

    /**
     * 获取玩家最后一次交互记录
     */
    public static InteractRecord getLastInteract(Player player) {
        if (player == null) {
            return null;
        }
        InteractRecord record = lastInteract.get(player.getUniqueId());
        if (record == null || System.currentTimeMillis() - record.time > INTERACT_MEMORY_MS) {
            return null;
        }
        return record;
    }

    /**
     * 清理玩家交互记录
     */
    public static void clearPlayerRecord(UUID uuid) {
        lastInteract.remove(uuid);
    }

    /**
     * 检查 ProtocolLib 是否可用
     */
    public boolean isProtocolLibAvailable() {
        try {
            Class.forName("com.comphenix.protocol.ProtocolLibrary");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * 获取 ProtocolManager（如果已初始化）
     */
    public ProtocolManager getProtocolManager() {
        return protocolManager;
    }

    /**
     * 点击类型枚举
     */
    public enum ClickType {
        LEFT_CLICK_BLOCK,       // 左键点击方块
        LEFT_CLICK_AIR,         // 左键点击空气
        RIGHT_CLICK_BLOCK,      // 右键点击方块
        RIGHT_CLICK_AIR,        // 右键点击空气
        RIGHT_CLICK_ENTITY,     // 右键点击实体
        LEFT_CLICK,             // 左键（任意）
        RIGHT_CLICK,            // 右键（任意）
        CLICK_ANY,              // 任意点击
        USE_ITEM                // 使用物品
    }

    /**
     * 交互记录
     */
    public static class InteractRecord {
        public final ClickType clickType;
        public final Material itemMaterial;
        public final Material blockMaterial;
        public final long time;

        public InteractRecord(ClickType clickType, Material itemMaterial, Material blockMaterial, long time) {
            this.clickType = clickType;
            this.itemMaterial = itemMaterial;
            this.blockMaterial = blockMaterial;
            this.time = time;
        }
    }
}
