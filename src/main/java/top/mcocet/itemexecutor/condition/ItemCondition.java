package top.mcocet.itemexecutor.condition;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * 物品检测条件：检测玩家手持或装备的物品
 * 可以检测主手、副手、头盔、胸甲、护腿、靴子等位置
 */
public class ItemCondition implements Condition {

    public enum ItemSlot {
        MAIN_HAND,      // 主手
        OFF_HAND,       // 副手
        HELMET,         // 头盔
        CHESTPLATE,     // 胸甲
        LEGGINGS,       // 护腿
        BOOTS           // 靴子
    }

    private final ItemSlot slot;
    private final Material material;
    private final String displayName;   // 可为 null，表示不检测名称
    private final boolean ignoreName;   // 是否忽略名称检测

    public ItemCondition(ItemSlot slot, Material material) {
        this(slot, material, null, true);
    }

    public ItemCondition(ItemSlot slot, Material material, String displayName) {
        this(slot, material, displayName, false);
    }

    public ItemCondition(ItemSlot slot, Material material, String displayName, boolean ignoreName) {
        this.slot = slot;
        this.material = material;
        this.displayName = displayName;
        this.ignoreName = ignoreName;
    }

    @Override
    public boolean check(Player player) {
        if (player == null || material == null) {
            return false;
        }
        ItemStack item = getItemInSlot(player);
        if (item == null || item.getType() != material) {
            return false;
        }
        if (!ignoreName && displayName != null) {
            if (!item.hasItemMeta() || item.getItemMeta().getDisplayName() == null) {
                return false;
            }
            return displayName.equals(item.getItemMeta().getDisplayName());
        }
        return true;
    }

    private ItemStack getItemInSlot(Player player) {
        switch (slot) {
            case MAIN_HAND:
                return player.getInventory().getItemInMainHand();
            case OFF_HAND:
                return player.getInventory().getItemInOffHand();
            case HELMET:
                return player.getInventory().getHelmet();
            case CHESTPLATE:
                return player.getInventory().getChestplate();
            case LEGGINGS:
                return player.getInventory().getLeggings();
            case BOOTS:
                return player.getInventory().getBoots();
            default:
                return null;
        }
    }

    @Override
    public String getType() {
        return "ITEM_" + slot.name() + "_" + material.name();
    }

    public ItemSlot getSlot() {
        return slot;
    }

    public Material getMaterial() {
        return material;
    }
}
