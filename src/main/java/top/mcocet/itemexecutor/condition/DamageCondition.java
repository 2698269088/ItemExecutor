package top.mcocet.itemexecutor.condition;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 伤害条件：检测玩家是否受到伤害、被特定实体伤害、被击杀等
 * 这是一个事件型条件，需要配合监听器使用
 */
public class DamageCondition implements Condition, Listener {

    public enum DamageType {
        ANY,                // 受到任何伤害
        BY_PLAYER,          // 被玩家伤害
        BY_ENTITY,          // 被实体伤害
        BY_MOB,             // 被怪物伤害
        BY_PROJECTILE,      // 被弹射物伤害
        FALL,               // 跌落伤害
        FIRE,               // 火焰伤害
        DROWNING,           // 溺水伤害
        STARVATION,         // 饥饿伤害
        VOID,               // 虚空伤害
        KILLED,             // 被击杀
        KILLED_BY_PLAYER    // 被玩家击杀
    }

    private final DamageType damageType;
    private final EntityType entityType;    // 用于 BY_ENTITY 时指定实体类型

    // 运行时状态记录
    private static final Map<UUID, Long> lastDamageTime = new HashMap<>();
    private static final Map<UUID, DamageType> lastDamageType = new HashMap<>();
    private static final Map<UUID, Long> lastDeathTime = new HashMap<>();
    private static final long DAMAGE_MEMORY_MS = 500; // 伤害记忆时间（500ms内认为刚受到伤害）

    public DamageCondition(DamageType damageType) {
        this(damageType, null);
    }

    public DamageCondition(DamageType damageType, EntityType entityType) {
        this.damageType = damageType;
        this.entityType = entityType;
    }

    @Override
    public boolean check(Player player) {
        if (player == null) {
            return false;
        }
        UUID uuid = player.getUniqueId();
        Long lastTime = lastDamageTime.get(uuid);

        // 检查是否在记忆时间内受到伤害
        if (lastTime == null || System.currentTimeMillis() - lastTime > DAMAGE_MEMORY_MS) {
            return false;
        }

        DamageType recordedType = lastDamageType.get(uuid);
        if (recordedType == null) {
            return false;
        }

        switch (damageType) {
            case ANY:
                return true;
            case BY_PLAYER:
                return recordedType == DamageType.BY_PLAYER;
            case BY_ENTITY:
                return recordedType == DamageType.BY_ENTITY || recordedType == DamageType.BY_PLAYER || recordedType == DamageType.BY_MOB;
            case BY_MOB:
                return recordedType == DamageType.BY_MOB;
            case BY_PROJECTILE:
                return recordedType == DamageType.BY_PROJECTILE;
            case FALL:
                return recordedType == DamageType.FALL;
            case FIRE:
                return recordedType == DamageType.FIRE;
            case DROWNING:
                return recordedType == DamageType.DROWNING;
            case STARVATION:
                return recordedType == DamageType.STARVATION;
            case VOID:
                return recordedType == DamageType.VOID;
            case KILLED:
                Long deathTime = lastDeathTime.get(uuid);
                return deathTime != null && System.currentTimeMillis() - deathTime <= DAMAGE_MEMORY_MS;
            case KILLED_BY_PLAYER:
                Long deathTime2 = lastDeathTime.get(uuid);
                return deathTime2 != null && System.currentTimeMillis() - deathTime2 <= DAMAGE_MEMORY_MS
                        && recordedType == DamageType.BY_PLAYER;
            default:
                return false;
        }
    }

    @Override
    public String getType() {
        if (entityType != null) {
            return "DAMAGE_" + damageType.name() + "_" + entityType.name();
        }
        return "DAMAGE_" + damageType.name();
    }

    public DamageType getDamageType() {
        return damageType;
    }

    // ===== 事件监听 =====

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getEntity();
        UUID uuid = player.getUniqueId();

        DamageType recordedType = DamageType.ANY;

        // 判断伤害来源
        if (event instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent entityEvent = (EntityDamageByEntityEvent) event;
            if (entityEvent.getDamager() instanceof Player) {
                recordedType = DamageType.BY_PLAYER;
            } else if (entityEvent.getDamager().getType() == EntityType.ARROW ||
                       entityEvent.getDamager().getType() == EntityType.SNOWBALL ||
                       entityEvent.getDamager().getType() == EntityType.EGG ||
                       entityEvent.getDamager().getType() == EntityType.TRIDENT ||
                       entityEvent.getDamager().getType() == EntityType.FIREBALL) {
                recordedType = DamageType.BY_PROJECTILE;
            } else if (entityEvent.getDamager().getType().isAlive()) {
                recordedType = DamageType.BY_MOB;
            } else {
                recordedType = DamageType.BY_ENTITY;
            }
        } else {
            switch (event.getCause()) {
                case FALL:
                    recordedType = DamageType.FALL;
                    break;
                case FIRE:
                case FIRE_TICK:
                case LAVA:
                case HOT_FLOOR:
                    recordedType = DamageType.FIRE;
                    break;
                case DROWNING:
                    recordedType = DamageType.DROWNING;
                    break;
                case STARVATION:
                    recordedType = DamageType.STARVATION;
                    break;
                case VOID:
                    recordedType = DamageType.VOID;
                    break;
                default:
                    recordedType = DamageType.ANY;
            }
        }

        lastDamageTime.put(uuid, System.currentTimeMillis());
        lastDamageType.put(uuid, recordedType);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        UUID uuid = event.getEntity().getUniqueId();
        lastDeathTime.put(uuid, System.currentTimeMillis());
    }

    /**
     * 清理玩家的伤害记录
     */
    public static void clearPlayerRecord(UUID uuid) {
        lastDamageTime.remove(uuid);
        lastDamageType.remove(uuid);
        lastDeathTime.remove(uuid);
    }
}
