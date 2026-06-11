package top.mcocet.itemexecutor.action;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

/**
 * 粒子效果动作：在玩家位置产生粒子效果
 * 支持：Bukkit内置粒子、自定义粒子名称、偏移量、速度、粒子数据等
 */
public class ParticleAction implements Action {

    private final Particle particle;
    private final String particleName;      // 用于自定义粒子名称
    private final int count;
    private final double offsetX;
    private final double offsetY;
    private final double offsetZ;
    private final double extra;             // 速度/额外数据
    private final boolean force;            // 是否强制显示（无视视野距离限制）
    private final double relativeX;         // 相对玩家位置的X偏移
    private final double relativeY;         // 相对玩家位置的Y偏移
    private final double relativeZ;         // 相对玩家位置的Z偏移

    public ParticleAction(Particle particle) {
        this(particle, 10, 0.5, 0.5, 0.5, 0.0, false, 0, 1, 0);
    }

    public ParticleAction(Particle particle, int count) {
        this(particle, count, 0.5, 0.5, 0.5, 0.0, false, 0, 1, 0);
    }

    public ParticleAction(Particle particle, int count, double offsetX, double offsetY, double offsetZ, double extra) {
        this(particle, count, offsetX, offsetY, offsetZ, extra, false, 0, 1, 0);
    }

    public ParticleAction(Particle particle, int count, double offsetX, double offsetY, double offsetZ,
                          double extra, boolean force, double relativeX, double relativeY, double relativeZ) {
        this.particle = particle;
        this.particleName = null;
        this.count = count;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.extra = extra;
        this.force = force;
        this.relativeX = relativeX;
        this.relativeY = relativeY;
        this.relativeZ = relativeZ;
    }

    public ParticleAction(String particleName, int count, double offsetX, double offsetY, double offsetZ, double extra) {
        this(particleName, count, offsetX, offsetY, offsetZ, extra, false, 0, 1, 0);
    }

    public ParticleAction(String particleName, int count, double offsetX, double offsetY, double offsetZ,
                          double extra, boolean force, double relativeX, double relativeY, double relativeZ) {
        this.particle = null;
        this.particleName = particleName;
        this.count = count;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.extra = extra;
        this.force = force;
        this.relativeX = relativeX;
        this.relativeY = relativeY;
        this.relativeZ = relativeZ;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        Location loc = player.getLocation().add(relativeX, relativeY, relativeZ);
        if (particle != null) {
            if (force) {
                player.getWorld().spawnParticle(particle, loc, count, offsetX, offsetY, offsetZ, extra, null, true);
            } else {
                player.getWorld().spawnParticle(particle, loc, count, offsetX, offsetY, offsetZ, extra);
            }
        }
    }

    @Override
    public String getType() {
        return "PARTICLE";
    }
}
