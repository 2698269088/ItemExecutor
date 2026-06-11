package top.mcocet.itemexecutor.action;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * 爆炸动作：在指定位置产生爆炸
 */
public class ExplosionAction implements Action {

    private final float power;
    private final boolean setFire;
    private final boolean breakBlocks;
    private final boolean relative;     // 是否相对玩家位置

    public ExplosionAction(float power) {
        this(power, false, false, false);
    }

    public ExplosionAction(float power, boolean setFire, boolean breakBlocks) {
        this(power, setFire, breakBlocks, false);
    }

    public ExplosionAction(float power, boolean setFire, boolean breakBlocks, boolean relative) {
        this.power = power;
        this.setFire = setFire;
        this.breakBlocks = breakBlocks;
        this.relative = relative;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        Location loc = player.getLocation();
        player.getWorld().createExplosion(loc.getX(), loc.getY(), loc.getZ(), power, setFire, breakBlocks);
    }

    @Override
    public String getType() {
        return "EXPLOSION";
    }
}
