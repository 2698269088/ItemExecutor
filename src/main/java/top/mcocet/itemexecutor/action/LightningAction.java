package top.mcocet.itemexecutor.action;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * 闪电动作：在指定位置召唤闪电
 */
public class LightningAction implements Action {

    private final boolean effectOnly;   // 是否只产生效果（不造成伤害）
    private final boolean relative;     // 是否相对玩家位置

    public LightningAction() {
        this(false, false);
    }

    public LightningAction(boolean effectOnly) {
        this(effectOnly, false);
    }

    public LightningAction(boolean effectOnly, boolean relative) {
        this.effectOnly = effectOnly;
        this.relative = relative;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        Location loc = player.getLocation();
        if (effectOnly) {
            player.getWorld().strikeLightningEffect(loc);
        } else {
            player.getWorld().strikeLightning(loc);
        }
    }

    @Override
    public String getType() {
        return "LIGHTNING" + (effectOnly ? "_EFFECT" : "");
    }
}
