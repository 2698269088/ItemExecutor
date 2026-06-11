package top.mcocet.itemexecutor.action;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

/**
 * 给予物品动作：给玩家添加物品到背包
 * 可以指定物品类型、数量、名称、Lore等
 */
public class GiveItemAction implements Action {

    private final Material material;
    private final int amount;
    private final String displayName;
    private final List<String> lore;

    public GiveItemAction(Material material) {
        this(material, 1, null, null);
    }

    public GiveItemAction(Material material, int amount) {
        this(material, amount, null, null);
    }

    public GiveItemAction(Material material, int amount, String displayName) {
        this(material, amount, displayName, null);
    }

    public GiveItemAction(Material material, int amount, String displayName, List<String> lore) {
        this.material = material;
        this.amount = amount;
        this.displayName = displayName;
        this.lore = lore;
    }

    @Override
    public void execute(Player player) {
        if (player == null || material == null) {
            return;
        }
        ItemStack item = new ItemStack(material, amount);
        if (displayName != null || lore != null) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                if (displayName != null) {
                    meta.setDisplayName(displayName);
                }
                if (lore != null) {
                    meta.setLore(lore);
                }
                item.setItemMeta(meta);
            }
        }
        player.getInventory().addItem(item);
    }

    @Override
    public String getType() {
        return "GIVE_ITEM_" + material.name();
    }
}
