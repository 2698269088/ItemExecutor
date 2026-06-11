package top.mcocet.itemexecutor.meta;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffectType;
import top.mcocet.itemexecutor.action.*;
import top.mcocet.itemexecutor.condition.*;

import java.util.*;

/**
 * 指令元注册表：管理所有可用的指令元
 * 每个指令元代表一个独立的行为单元（条件检测或动作执行）
 * 提供指令元的注册、查询和列举功能
 */
public class MetaRegistry {

    private final Map<String, ConditionMeta> conditionMetas = new HashMap<>();
    private final Map<String, ActionMeta> actionMetas = new HashMap<>();
    private final Set<String> disabledConditionMetas = new HashSet<>();
    private final Set<String> disabledActionMetas = new HashSet<>();

    public MetaRegistry() {
        registerDefaultMetas();
    }

    /**
     * 从配置加载禁用状态
     */
    public void loadDisabledMetas(List<String> disabledConditions, List<String> disabledActions) {
        // 先重置所有禁用状态
        for (ConditionMeta meta : conditionMetas.values()) {
            meta.setDisabled(false);
        }
        for (ActionMeta meta : actionMetas.values()) {
            meta.setDisabled(false);
        }
        disabledConditionMetas.clear();
        disabledActionMetas.clear();

        // 应用新的禁用状态
        if (disabledConditions != null) {
            for (String metaId : disabledConditions) {
                ConditionMeta meta = conditionMetas.get(metaId);
                if (meta != null) {
                    meta.setDisabled(true);
                    disabledConditionMetas.add(metaId);
                }
            }
        }
        if (disabledActions != null) {
            for (String metaId : disabledActions) {
                ActionMeta meta = actionMetas.get(metaId);
                if (meta != null) {
                    meta.setDisabled(true);
                    disabledActionMetas.add(metaId);
                }
            }
        }
    }

    /**
     * 获取被禁用的条件指令元ID列表
     */
    public List<String> getDisabledConditionMetaIds() {
        return new ArrayList<>(disabledConditionMetas);
    }

    /**
     * 获取被禁用的动作指令元ID列表
     */
    public List<String> getDisabledActionMetaIds() {
        return new ArrayList<>(disabledActionMetas);
    }

    /**
     * 禁用条件指令元
     */
    public boolean disableConditionMeta(String metaId) {
        ConditionMeta meta = conditionMetas.get(metaId);
        if (meta != null) {
            meta.setDisabled(true);
            disabledConditionMetas.add(metaId);
            return true;
        }
        return false;
    }

    /**
     * 启用条件指令元
     */
    public boolean enableConditionMeta(String metaId) {
        ConditionMeta meta = conditionMetas.get(metaId);
        if (meta != null) {
            meta.setDisabled(false);
            disabledConditionMetas.remove(metaId);
            return true;
        }
        return false;
    }

    /**
     * 禁用动作指令元
     */
    public boolean disableActionMeta(String metaId) {
        ActionMeta meta = actionMetas.get(metaId);
        if (meta != null) {
            meta.setDisabled(true);
            disabledActionMetas.add(metaId);
            return true;
        }
        return false;
    }

    /**
     * 启用动作指令元
     */
    public boolean enableActionMeta(String metaId) {
        ActionMeta meta = actionMetas.get(metaId);
        if (meta != null) {
            meta.setDisabled(false);
            disabledActionMetas.remove(metaId);
            return true;
        }
        return false;
    }

    /**
     * 注册默认的条件指令元和动作指令元
     */
    private void registerDefaultMetas() {
        // ========== 行为条件指令元 ==========
        for (BehaviorCondition.BehaviorType type : BehaviorCondition.BehaviorType.values()) {
            String metaId = "behavior." + type.name().toLowerCase();
            String desc = "检测玩家是否正在" + getBehaviorDescription(type);
            conditionMetas.put(metaId, new ConditionMeta(
                    metaId, "behavior", desc,
                    new BehaviorCondition(type)
            ));
        }

        // ========== 物品条件指令元 ==========
        conditionMetas.put("item.main_hand.diamond_sword", new ConditionMeta(
                "item.main_hand.diamond_sword",
                "item",
                "检测主手是否持有钻石剑",
                new ItemCondition(ItemCondition.ItemSlot.MAIN_HAND, Material.DIAMOND_SWORD)
        ));
        conditionMetas.put("item.main_hand.golden_apple", new ConditionMeta(
                "item.main_hand.golden_apple",
                "item",
                "检测主手是否持有金苹果",
                new ItemCondition(ItemCondition.ItemSlot.MAIN_HAND, Material.GOLDEN_APPLE)
        ));
        conditionMetas.put("item.helmet.diamond", new ConditionMeta(
                "item.helmet.diamond",
                "item",
                "检测是否佩戴钻石头盔",
                new ItemCondition(ItemCondition.ItemSlot.HELMET, Material.DIAMOND_HELMET)
        ));
        conditionMetas.put("item.boots.leather", new ConditionMeta(
                "item.boots.leather",
                "item",
                "检测是否穿着皮革靴子",
                new ItemCondition(ItemCondition.ItemSlot.BOOTS, Material.LEATHER_BOOTS)
        ));

        // ========== 状态条件指令元 ==========
        conditionMetas.put("status.health.low", new ConditionMeta(
                "status.health.low",
                "status",
                "检测玩家生命值是否较低（<=4）",
                new StatusCondition(StatusCondition.StatusType.HEALTH,
                        StatusCondition.CompareType.LESS_EQUAL, 4)
        ));
        conditionMetas.put("status.health.critical", new ConditionMeta(
                "status.health.critical",
                "status",
                "检测玩家生命值是否危急（<=2）",
                new StatusCondition(StatusCondition.StatusType.HEALTH,
                        StatusCondition.CompareType.LESS_EQUAL, 2)
        ));
        conditionMetas.put("status.hunger.starving", new ConditionMeta(
                "status.hunger.starving",
                "status",
                "检测玩家是否饥饿（<=6）",
                new StatusCondition(StatusCondition.StatusType.HUNGER,
                        StatusCondition.CompareType.LESS_EQUAL, 6)
        ));
        conditionMetas.put("status.world.overworld", new ConditionMeta(
                "status.world.overworld",
                "status",
                "检测玩家是否在主世界",
                new StatusCondition(StatusCondition.StatusType.WORLD, "world")
        ));
        conditionMetas.put("status.potion.speed", new ConditionMeta(
                "status.potion.speed",
                "status",
                "检测玩家是否有速度药水效果",
                new StatusCondition(PotionEffectType.SPEED)
        ));
        conditionMetas.put("status.potion.invisibility", new ConditionMeta(
                "status.potion.invisibility",
                "status",
                "检测玩家是否有隐身药水效果",
                new StatusCondition(PotionEffectType.INVISIBILITY)
        ));

        // ========== 伤害条件指令元 ==========
        for (DamageCondition.DamageType type : DamageCondition.DamageType.values()) {
            String metaId = "damage." + type.name().toLowerCase();
            String desc = getDamageDescription(type);
            conditionMetas.put(metaId, new ConditionMeta(
                    metaId, "damage", desc,
                    new DamageCondition(type)
            ));
        }

        // ========== 位置条件指令元 ==========
        conditionMetas.put("location.in_water", new ConditionMeta(
                "location.in_water",
                "location",
                "检测玩家是否在水中",
                new LocationCondition(LocationCondition.LocationType.IN_WATER)
        ));
        conditionMetas.put("location.in_lava", new ConditionMeta(
                "location.in_lava",
                "location",
                "检测玩家是否在岩浆中",
                new LocationCondition(LocationCondition.LocationType.IN_LAVA)
        ));
        conditionMetas.put("location.on_ground", new ConditionMeta(
                "location.on_ground",
                "location",
                "检测玩家是否在地面上",
                new LocationCondition(LocationCondition.LocationType.ON_GROUND)
        ));
        conditionMetas.put("location.in_nether", new ConditionMeta(
                "location.in_nether",
                "location",
                "检测玩家是否在下界",
                new LocationCondition(LocationCondition.LocationType.IN_NETHER)
        ));
        conditionMetas.put("location.in_end", new ConditionMeta(
                "location.in_end",
                "location",
                "检测玩家是否在末地",
                new LocationCondition(LocationCondition.LocationType.IN_END)
        ));
        conditionMetas.put("location.height.high", new ConditionMeta(
                "location.height.high",
                "location",
                "检测玩家是否在高处（Y>100）",
                new LocationCondition(LocationCondition.LocationType.HEIGHT,
                        LocationCondition.CompareType.GREATER, 100)
        ));
        conditionMetas.put("location.height.low", new ConditionMeta(
                "location.height.low",
                "location",
                "检测玩家是否在低处（Y<30）",
                new LocationCondition(LocationCondition.LocationType.HEIGHT,
                        LocationCondition.CompareType.LESS, 30)
        ));
        conditionMetas.put("location.in_cave", new ConditionMeta(
                "location.in_cave",
                "location",
                "检测玩家是否在洞穴中",
                new LocationCondition(LocationCondition.LocationType.IN_CAVE)
        ));

        // ========== 时间条件指令元 ==========
        for (TimeCondition.TimeType type : TimeCondition.TimeType.values()) {
            String metaId = "time." + type.name().toLowerCase();
            String desc = getTimeDescription(type);
            conditionMetas.put(metaId, new ConditionMeta(
                    metaId, "time", desc,
                    new TimeCondition(type)
            ));
        }

        // ========== 交互条件指令元 ==========
        conditionMetas.put("interact.left_click", new ConditionMeta(
                "interact.left_click",
                "interact",
                "检测玩家是否左键点击（方块或空气）",
                new InteractCondition(InteractCondition.InteractType.LEFT_CLICK)
        ));
        conditionMetas.put("interact.left_click_block", new ConditionMeta(
                "interact.left_click_block",
                "interact",
                "检测玩家是否左键点击方块",
                new InteractCondition(InteractCondition.InteractType.LEFT_CLICK_BLOCK)
        ));
        conditionMetas.put("interact.right_click", new ConditionMeta(
                "interact.right_click",
                "interact",
                "检测玩家是否右键点击（方块或空气）",
                new InteractCondition(InteractCondition.InteractType.RIGHT_CLICK)
        ));
        conditionMetas.put("interact.right_click_block", new ConditionMeta(
                "interact.right_click_block",
                "interact",
                "检测玩家是否右键点击方块",
                new InteractCondition(InteractCondition.InteractType.RIGHT_CLICK_BLOCK)
        ));
        conditionMetas.put("interact.use_item", new ConditionMeta(
                "interact.use_item",
                "interact",
                "检测玩家是否使用物品",
                new InteractCondition(InteractCondition.InteractType.USE_ITEM)
        ));

        // ========== 目标条件指令元 ==========
        conditionMetas.put("target.looking_at_player", new ConditionMeta(
                "target.looking_at_player",
                "target",
                "检测玩家是否看向其他玩家",
                new TargetCondition(TargetCondition.TargetType.LOOKING_AT_PLAYER)
        ));
        conditionMetas.put("target.looking_at_mob", new ConditionMeta(
                "target.looking_at_mob",
                "target",
                "检测玩家是否看向怪物",
                new TargetCondition(TargetCondition.TargetType.LOOKING_AT_MOB)
        ));
        conditionMetas.put("target.looking_at_block", new ConditionMeta(
                "target.looking_at_block",
                "target",
                "检测玩家是否看向方块",
                new TargetCondition(TargetCondition.TargetType.LOOKING_AT_BLOCK)
        ));

        // ========== 动作指令元 ==========
        // 传送
        actionMetas.put("action.teleport.home", new ActionMeta(
                "action.teleport.home",
                "teleport",
                "传送玩家到出生点(0,64,0)",
                new TeleportAction(0, 64, 0, false)
        ));
        actionMetas.put("action.teleport.up", new ActionMeta(
                "action.teleport.up",
                "teleport",
                "传送玩家向上10格",
                new TeleportAction(0, 10, 0, true)
        ));

        // 药水效果
        actionMetas.put("action.potion.speed", new ActionMeta(
                "action.potion.speed",
                "potion",
                "给予玩家速度II效果(10秒)",
                new PotionEffectAction(PotionEffectType.SPEED, 200, 1)
        ));
        actionMetas.put("action.potion.jump", new ActionMeta(
                "action.potion.jump",
                "potion",
                "给予玩家跳跃提升II效果(10秒)",
                new PotionEffectAction(PotionEffectType.JUMP, 200, 1)
        ));
        actionMetas.put("action.potion.heal", new ActionMeta(
                "action.potion.heal",
                "potion",
                "给予玩家瞬间治疗效果",
                new PotionEffectAction(PotionEffectType.HEAL, 1, 1)
        ));
        actionMetas.put("action.potion.regeneration", new ActionMeta(
                "action.potion.regeneration",
                "potion",
                "给予玩家再生效果(10秒)",
                new PotionEffectAction(PotionEffectType.REGENERATION, 200, 1)
        ));
        actionMetas.put("action.potion.invisibility", new ActionMeta(
                "action.potion.invisibility",
                "potion",
                "给予玩家隐身效果(30秒)",
                new PotionEffectAction(PotionEffectType.INVISIBILITY, 600, 0)
        ));

        // 召唤实体
        actionMetas.put("action.spawn.wolf", new ActionMeta(
                "action.spawn.wolf",
                "spawn",
                "召唤狼",
                new SpawnEntityAction(org.bukkit.entity.EntityType.WOLF)
        ));
        actionMetas.put("action.spawn.zombie", new ActionMeta(
                "action.spawn.zombie",
                "spawn",
                "召唤僵尸",
                new SpawnEntityAction(org.bukkit.entity.EntityType.ZOMBIE)
        ));
        actionMetas.put("action.spawn.creeper", new ActionMeta(
                "action.spawn.creeper",
                "spawn",
                "召唤苦力怕",
                new SpawnEntityAction(org.bukkit.entity.EntityType.CREEPER)
        ));

        // 给予物品
        actionMetas.put("action.give.golden_apple", new ActionMeta(
                "action.give.golden_apple",
                "give",
                "给予金苹果",
                new GiveItemAction(Material.GOLDEN_APPLE, 1)
        ));
        actionMetas.put("action.give.diamond", new ActionMeta(
                "action.give.diamond",
                "give",
                "给予钻石",
                new GiveItemAction(Material.DIAMOND, 1)
        ));

        // 治疗/伤害
        actionMetas.put("action.heal.full", new ActionMeta(
                "action.heal.full",
                "heal",
                "恢复全部生命值",
                new HealAction(100, true)
        ));
        actionMetas.put("action.heal.half", new ActionMeta(
                "action.heal.half",
                "heal",
                "恢复50%生命值",
                new HealAction(50, true)
        ));

        // 爆炸/闪电
        actionMetas.put("action.explosion.small", new ActionMeta(
                "action.explosion.small",
                "explosion",
                "小爆炸(不破坏方块)",
                new ExplosionAction(2.0f, false, false)
        ));
        actionMetas.put("action.lightning.effect", new ActionMeta(
                "action.lightning.effect",
                "lightning",
                "闪电效果(无伤害)",
                new LightningAction(true)
        ));

        // 音效
        actionMetas.put("action.sound.level_up", new ActionMeta(
                "action.sound.level_up",
                "sound",
                "播放升级音效",
                new SoundAction(Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f)
        ));
        actionMetas.put("action.sound.note", new ActionMeta(
                "action.sound.note",
                "sound",
                "播放音符音效",
                new SoundAction(Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f)
        ));

        // 粒子效果
        actionMetas.put("action.particle.flame", new ActionMeta(
                "action.particle.flame",
                "particle",
                "火焰粒子效果",
                new ParticleAction(Particle.FLAME, 20, 0.3, 0.3, 0.3, 0.05)
        ));
        actionMetas.put("action.particle.heart", new ActionMeta(
                "action.particle.heart",
                "particle",
                "爱心粒子效果",
                new ParticleAction(Particle.HEART, 10, 0.5, 0.5, 0.5, 0.1)
        ));
        actionMetas.put("action.particle.portal", new ActionMeta(
                "action.particle.portal",
                "particle",
                "传送门粒子效果",
                new ParticleAction(Particle.PORTAL, 50, 0.5, 1.0, 0.5, 1.0)
        ));

        // 消息
        actionMetas.put("action.message.notify", new ActionMeta(
                "action.message.notify",
                "message",
                "发送通知消息",
                new MessageAction("&a指令元已触发！")
        ));
        actionMetas.put("action.message.warning", new ActionMeta(
                "action.message.warning",
                "message",
                "发送警告消息",
                new MessageAction("&c警告！")
        ));

        // 命令
        actionMetas.put("action.command.say", new ActionMeta(
                "action.command.say",
                "command",
                "广播玩家触发规则",
                new CommandAction("say {player} 触发了规则！")
        ));
        actionMetas.put("action.command.give_diamond", new ActionMeta(
                "action.command.give_diamond",
                "command",
                "给予玩家钻石",
                new CommandAction("give {player} diamond 1")
        ));

        // 标题/副标题
        actionMetas.put("action.title.notify", new ActionMeta(
                "action.title.notify",
                "title",
                "发送标题通知",
                new MessageAction("&a规则已触发！", MessageAction.MessageType.TITLE)
        ));
        actionMetas.put("action.actionbar.info", new ActionMeta(
                "action.actionbar.info",
                "actionbar",
                "发送动作栏信息",
                new MessageAction("&7当前生命值: {health}/{maxhealth}", MessageAction.MessageType.ACTION_BAR)
        ));
        actionMetas.put("action.broadcast.alert", new ActionMeta(
                "action.broadcast.alert",
                "broadcast",
                "广播警告消息",
                new MessageAction("&c警告！玩家 {player} 触发了特殊规则！", MessageAction.MessageType.BROADCAST)
        ));

        // 更多粒子效果
        actionMetas.put("action.particle.smoke", new ActionMeta(
                "action.particle.smoke",
                "particle",
                "烟雾粒子效果",
                new ParticleAction(Particle.SMOKE_NORMAL, 30, 0.3, 0.5, 0.3, 0.05, false, 0, 0.5, 0)
        ));
        actionMetas.put("action.particle.water", new ActionMeta(
                "action.particle.water",
                "particle",
                "水滴粒子效果",
                new ParticleAction(Particle.WATER_DROP, 20, 0.2, 0.2, 0.2, 0.1, false, 0, 1, 0)
        ));

        // 更多音效
        actionMetas.put("action.sound.anvil", new ActionMeta(
                "action.sound.anvil",
                "sound",
                "铁砧音效",
                new SoundAction(Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f)
        ));
        actionMetas.put("action.sound.explode", new ActionMeta(
                "action.sound.explode",
                "sound",
                "爆炸音效",
                new SoundAction(Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f, true)
        ));
    }

    /**
     * 注册条件指令元
     */
    public void registerConditionMeta(ConditionMeta meta) {
        conditionMetas.put(meta.getMetaId(), meta);
    }

    /**
     * 注册动作指令元
     */
    public void registerActionMeta(ActionMeta meta) {
        actionMetas.put(meta.getMetaId(), meta);
    }

    /**
     * 获取条件指令元
     */
    public ConditionMeta getConditionMeta(String metaId) {
        return conditionMetas.get(metaId);
    }

    /**
     * 获取动作指令元
     */
    public ActionMeta getActionMeta(String metaId) {
        return actionMetas.get(metaId);
    }

    /**
     * 获取所有条件指令元
     */
    public Collection<ConditionMeta> getAllConditionMetas() {
        return conditionMetas.values();
    }

    /**
     * 获取所有动作指令元
     */
    public Collection<ActionMeta> getAllActionMetas() {
        return actionMetas.values();
    }

    /**
     * 获取所有条件指令元ID
     */
    public Set<String> getConditionMetaIds() {
        return conditionMetas.keySet();
    }

    /**
     * 获取所有动作指令元ID
     */
    public Set<String> getActionMetaIds() {
        return actionMetas.keySet();
    }

    private String getBehaviorDescription(BehaviorCondition.BehaviorType type) {
        switch (type) {
            case SPRINTING: return "奔跑";
            case JUMPING: return "跳跃";
            case SWIMMING: return "游泳";
            case SNEAKING: return "潜行";
            case FLYING: return "飞行";
            case GLIDING: return "滑翔";
            case RIDING: return "骑乘";
            case SLEEPING: return "睡觉";
            default: return type.name();
        }
    }

    private String getDamageDescription(DamageCondition.DamageType type) {
        switch (type) {
            case ANY: return "检测玩家是否受到任何伤害";
            case BY_PLAYER: return "检测玩家是否被其他玩家伤害";
            case BY_ENTITY: return "检测玩家是否被实体伤害";
            case BY_MOB: return "检测玩家是否被怪物伤害";
            case BY_PROJECTILE: return "检测玩家是否被弹射物伤害";
            case FALL: return "检测玩家是否受到跌落伤害";
            case FIRE: return "检测玩家是否受到火焰伤害";
            case DROWNING: return "检测玩家是否受到溺水伤害";
            case STARVATION: return "检测玩家是否受到饥饿伤害";
            case VOID: return "检测玩家是否受到虚空伤害";
            case KILLED: return "检测玩家是否被击杀";
            case KILLED_BY_PLAYER: return "检测玩家是否被其他玩家击杀";
            default: return type.name();
        }
    }

    private String getTimeDescription(TimeCondition.TimeType type) {
        switch (type) {
            case DAY: return "检测是否为白天";
            case NIGHT: return "检测是否为夜晚";
            case DAWN: return "检测是否为黎明";
            case DUSK: return "检测是否为黄昏";
            case NOON: return "检测是否为正午";
            case MIDNIGHT: return "检测是否为午夜";
            case TIME_RANGE: return "检测是否在指定时间范围内";
            case WEATHER_CLEAR: return "检测是否为晴天";
            case WEATHER_RAIN: return "检测是否为雨天";
            case WEATHER_STORM: return "检测是否为雷暴";
            case WEATHER_THUNDER: return "检测是否打雷";
            default: return type.name();
        }
    }
}
