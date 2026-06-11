package top.mcocet.itemexecutor.action;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

/**
 * 治疗动作：恢复玩家的生命值
 */
public class HealAction implements Action {

    private final double amount;
    private final boolean percentage;   // 是否为百分比

    public HealAction(double amount) {
        this(amount, false);
    }

    public HealAction(double amount, boolean percentage) {
        this.amount = amount;
        this.percentage = percentage;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        double healAmount = amount;
        if (percentage) {
            double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            healAmount = maxHealth * (amount / 100.0);
        }
        double newHealth = Math.min(player.getHealth() + healAmount,
                player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        player.setHealth(newHealth);
    }

    @Override
    public String getType() {
        return "HEAL" + (percentage ? "_PERCENT" : "");
    }
}
