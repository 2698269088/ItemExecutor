package top.mcocet.itemexecutor.action;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * 药水效果动作：给玩家添加或移除药水效果
 * 可以指定效果类型、持续时间、等级、粒子效果、图标显示等
 */
public class PotionEffectAction implements Action {

    private final PotionEffectType effectType;
    private final int duration;     // 持续时间（tick，20 tick = 1秒）
    private final int amplifier;    // 等级（0 = I级，1 = II级）
    private final boolean ambient;
    private final boolean particles;
    private final boolean icon;
    private final boolean remove;   // 是否为移除效果
    private final boolean overwrite;// 是否覆盖已有效果

    /**
     * 添加药水效果
     */
    public PotionEffectAction(PotionEffectType effectType, int duration, int amplifier) {
        this(effectType, duration, amplifier, false, true, true, false, true);
    }

    /**
     * 添加药水效果（完整参数）
     */
    public PotionEffectAction(PotionEffectType effectType, int duration, int amplifier,
                              boolean ambient, boolean particles, boolean icon) {
        this(effectType, duration, amplifier, ambient, particles, icon, false, true);
    }

    /**
     * 添加/移除药水效果（最完整参数）
     *
     * @param effectType 效果类型
     * @param duration 持续时间
     * @param amplifier 等级
     * @param ambient 是否环境效果（信标效果）
     * @param particles 是否显示粒子
     * @param icon 是否显示图标
     * @param remove 是否为移除效果
     * @param overwrite 是否覆盖已有效果
     */
    public PotionEffectAction(PotionEffectType effectType, int duration, int amplifier,
                              boolean ambient, boolean particles, boolean icon,
                              boolean remove, boolean overwrite) {
        this.effectType = effectType;
        this.duration = duration;
        this.amplifier = amplifier;
        this.ambient = ambient;
        this.particles = particles;
        this.icon = icon;
        this.remove = remove;
        this.overwrite = overwrite;
    }

    /**
     * 移除药水效果
     */
    public static PotionEffectAction removeEffect(PotionEffectType effectType) {
        return new PotionEffectAction(effectType, 0, 0, false, false, false, true, false);
    }

    /**
     * 清除所有药水效果
     */
    public static PotionEffectAction clearAllEffects() {
        return new PotionEffectAction(null, 0, 0, false, false, false, true, false);
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        // 清除所有效果
        if (effectType == null && remove) {
            for (PotionEffect effect : player.getActivePotionEffects()) {
                player.removePotionEffect(effect.getType());
            }
            return;
        }
        if (effectType == null) {
            return;
        }
        // 移除指定效果
        if (remove) {
            player.removePotionEffect(effectType);
            return;
        }
        // 添加效果
        PotionEffect effect = new PotionEffect(effectType, duration, amplifier, ambient, particles, icon);
        if (overwrite) {
            player.addPotionEffect(effect, true);
        } else {
            player.addPotionEffect(effect);
        }
    }

    @Override
    public String getType() {
        if (remove) {
            return "POTION_REMOVE_" + (effectType != null ? effectType.getName() : "ALL");
        }
        return "POTION_EFFECT_" + effectType.getName();
    }
}
