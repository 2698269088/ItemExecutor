package top.mcocet.itemexecutor.action;

import org.bukkit.entity.Player;

/**
 * 伤害动作：对玩家造成伤害
 */
public class DamageAction implements Action {

    private final double amount;
    private final boolean ignoreArmor;  // 是否无视护甲

    public DamageAction(double amount) {
        this(amount, false);
    }

    public DamageAction(double amount, boolean ignoreArmor) {
        this.amount = amount;
        this.ignoreArmor = ignoreArmor;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        if (ignoreArmor) {
            player.damage(amount);
        } else {
            player.damage(amount);
        }
    }

    @Override
    public String getType() {
        return "DAMAGE" + (ignoreArmor ? "_IGNORE_ARMOR" : "");
    }
}
