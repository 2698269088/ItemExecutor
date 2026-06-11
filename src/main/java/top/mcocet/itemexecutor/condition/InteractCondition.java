package top.mcocet.itemexecutor.condition;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 交互条件：检测玩家的交互行为
 * 例如：左键点击方块、右键点击方块、使用特定物品等
 */
public class InteractCondition implements Condition, Listener {

    public enum InteractType {
        LEFT_CLICK_BLOCK,       // 左键点击方块
        RIGHT_CLICK_BLOCK,      // 右键点击方块
        LEFT_CLICK_AIR,         // 左键点击空气
        RIGHT_CLICK_AIR,        // 右键点击空气
        PHYSICAL,               // 物理交互（踩压力板等）
        CLICK_ANY,              // 任何点击
        USE_ITEM,               // 使用物品
        USE_SPECIFIC_ITEM       // 使用特定物品
    }

    private final InteractType interactType;
    private final Material itemMaterial;    // 用于 USE_SPECIFIC_ITEM
    private final Material blockMaterial;   // 用于点击特定方块

    // 运行时状态
    private static final Map<UUID, InteractRecord> lastInteract = new HashMap<>();
    private static final long INTERACT_MEMORY_MS = 500;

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

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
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

    // ===== 事件监听 =====

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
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
