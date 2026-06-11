package top.mcocet.itemexecutor.config;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionEffectType;
import top.mcocet.itemexecutor.ItemExecutor;
import top.mcocet.itemexecutor.action.*;
import top.mcocet.itemexecutor.condition.*;
import top.mcocet.itemexecutor.rule.Rule;
import top.mcocet.itemexecutor.rule.RuleManager;
import top.mcocet.itemexecutor.timer.ConditionTimer;
import top.mcocet.itemexecutor.timer.RuleTimer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * 配置加载器：从 rules/ 文件夹读取每个规则文件并注册到 RuleManager
 * 每个 .yml 文件对应一条规则，文件名即为规则ID
 */
public class ConfigLoader {

    private final ItemExecutor plugin;
    private final RuleManager ruleManager;
    private File rulesFolder;

    public ConfigLoader(ItemExecutor plugin, RuleManager ruleManager) {
        this.plugin = plugin;
        this.ruleManager = ruleManager;
    }

    /**
     * 加载配置文件
     */
    public void load() {
        // 保存默认配置
        plugin.saveDefaultConfig();
        FileConfiguration config = plugin.getConfig();

        // 加载指令元禁用状态
        loadMetaDisabledStatus(config);

        // 初始化规则文件夹
        initRulesFolder();

        // 释放 rule.md 文档
        saveRuleDoc();

        // 加载规则
        loadRulesFromFolder();

        plugin.getLogger().info("已加载 " + ruleManager.getRuleCount() + " 条规则");
    }

    /**
     * 从主配置加载指令元禁用状态
     */
    private void loadMetaDisabledStatus(FileConfiguration config) {
        ConfigurationSection metaSection = config.getConfigurationSection("meta");
        if (metaSection == null) {
            return;
        }

        List<String> disabledConditions = metaSection.getStringList("disabled_conditions");
        List<String> disabledActions = metaSection.getStringList("disabled_actions");

        plugin.getMetaRegistry().loadDisabledMetas(disabledConditions, disabledActions);

        int disabledCount = disabledConditions.size() + disabledActions.size();
        if (disabledCount > 0) {
            plugin.getLogger().info("已从配置加载 " + disabledCount + " 个禁用的指令元");
        }
    }

    /**
     * 重新加载配置
     */
    public void reload() {
        plugin.reloadConfig();
        ruleManager.clearRules();
        load();
    }

    /**
     * 初始化规则文件夹
     */
    private void initRulesFolder() {
        rulesFolder = new File(plugin.getDataFolder(), "rules");
        if (!rulesFolder.exists()) {
            rulesFolder.mkdirs();
            plugin.getLogger().info("已创建规则文件夹: " + rulesFolder.getPath());
            // 创建示例规则文件
            createExampleRule();
        }
    }

    /**
     * 创建示例规则文件
     */
    private void createExampleRule() {
        // 示例1：奔跑加速
        File exampleFile1 = new File(rulesFolder, "example_sprint_speed.yml");
        if (!exampleFile1.exists()) {
            try {
                String content = "# 示例规则：手持钻石剑奔跑时获得速度效果\n" +
                        "name: \"奔跑加速\"\n" +
                        "enabled: true\n" +
                        "cooldown: 100\n" +
                        "conditions:\n" +
                        "  behavior:\n" +
                        "    - SPRINTING\n" +
                        "  items:\n" +
                        "    main_hand:\n" +
                        "      material: DIAMOND_SWORD\n" +
                        "actions:\n" +
                        "  potion:\n" +
                        "    SPEED:\n" +
                        "      duration: 100\n" +
                        "      level: 1\n" +
                        "  messages:\n" +
                        "    - \"&a你感受到了风的力量！\"\n";
                Files.write(exampleFile1.toPath(), content.getBytes());
            } catch (IOException e) {
                plugin.getLogger().warning("创建示例规则文件失败: " + e.getMessage());
            }
        }

        // 示例2：海洋之心 - 游泳时获得夜视和水肺
        File exampleFile2 = new File(rulesFolder, "ocean_heart_swim.yml");
        if (!exampleFile2.exists()) {
            try {
                String content = "# 示例规则：手持海洋之心游泳时获得海洋祝福\n" +
                        "name: \"海洋祝福\"\n" +
                        "enabled: true\n" +
                        "cooldown: 300\n" +
                        "conditions:\n" +
                        "  behavior:\n" +
                        "    - SWIMMING\n" +
                        "  items:\n" +
                        "    main_hand:\n" +
                        "      material: HEART_OF_THE_SEA\n" +
                        "actions:\n" +
                        "  particle:\n" +
                        "    name: \"VILLAGER_HAPPY\"\n" +
                        "    count: 30\n" +
                        "    offset_x: 0.5\n" +
                        "    offset_y: 0.5\n" +
                        "    offset_z: 0.5\n" +
                        "    extra: 0.05\n" +
                        "    relative_y: 0.5\n" +
                        "  potion:\n" +
                        "    NIGHT_VISION:\n" +
                        "      duration: 200\n" +
                        "      level: 0\n" +
                        "    WATER_BREATHING:\n" +
                        "      duration: 200\n" +
                        "      level: 0\n" +
                        "  messages:\n" +
                        "    - \"&b你感受到了海洋的庇护！\"\n" +
                        "  sound:\n" +
                        "    name: \"AMBIENT_UNDERWATER_ENTER\"\n" +
                        "    volume: 1.0\n" +
                        "    pitch: 1.2\n";
                Files.write(exampleFile2.toPath(), content.getBytes());
                plugin.getLogger().info("已创建示例规则: ocean_heart_swim.yml");
            } catch (IOException e) {
                plugin.getLogger().warning("创建示例规则文件失败: " + e.getMessage());
            }
        }

        // 示例3：计时器示例 - 持续奔跑3秒后才触发
        File exampleFile3 = new File(rulesFolder, "timer_sprint_example.yml");
        if (!exampleFile3.exists()) {
            try {
                String content = "# 示例规则：计时器演示 - 持续奔跑3秒后才触发\n" +
                        "name: \"持久奔跑者\"\n" +
                        "enabled: true\n" +
                        "cooldown: 100\n" +
                        "conditions:\n" +
                        "  behavior:\n" +
                        "    - SPRINTING\n" +
                        "  items:\n" +
                        "    main_hand:\n" +
                        "      material: IRON_SWORD\n" +
                        "# 计时器配置：所有条件需要持续满足 60 tick（3秒）\n" +
                        "timer:\n" +
                        "  global: 60\n" +
                        "actions:\n" +
                        "  potion:\n" +
                        "    SPEED:\n" +
                        "      duration: 100\n" +
                        "      level: 1\n" +
                        "  messages:\n" +
                        "    - \"&a你保持了3秒的奔跑！获得速度加成！\"\n" +
                        "  sound:\n" +
                        "    name: \"ENTITY_PLAYER_LEVELUP\"\n" +
                        "    volume: 1.0\n" +
                        "    pitch: 1.0\n";
                Files.write(exampleFile3.toPath(), content.getBytes());
                plugin.getLogger().info("已创建示例规则: timer_sprint_example.yml");
            } catch (IOException e) {
                plugin.getLogger().warning("创建示例规则文件失败: " + e.getMessage());
            }
        }
    }

    /**
     * 释放 rule.md 文档到插件目录
     */
    private void saveRuleDoc() {
        File docFile = new File(plugin.getDataFolder(), "rule.md");
        if (!docFile.exists()) {
            try (InputStream in = plugin.getResource("rule.md")) {
                if (in != null) {
                    Files.copy(in, docFile.toPath());
                    plugin.getLogger().info("已释放规则配置文档: rule.md");
                }
            } catch (IOException e) {
                plugin.getLogger().warning("释放 rule.md 失败: " + e.getMessage());
            }
        }
    }

    /**
     * 从 rules 文件夹加载所有规则文件
     */
    private void loadRulesFromFolder() {
        File[] ruleFiles = rulesFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (ruleFiles == null || ruleFiles.length == 0) {
            plugin.getLogger().warning("规则文件夹中没有找到 .yml 规则文件");
            return;
        }

        for (File ruleFile : ruleFiles) {
            String ruleId = ruleFile.getName().replace(".yml", "");
            try {
                FileConfiguration ruleConfig = YamlConfiguration.loadConfiguration(ruleFile);
                Rule rule = parseRule(ruleId, ruleConfig);
                if (rule != null) {
                    ruleManager.registerRule(rule);
                    plugin.getLogger().info("已加载规则: " + ruleId);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("加载规则文件 " + ruleFile.getName() + " 时出错: " + e.getMessage());
            }
        }
    }

    /**
     * 加载单个规则文件
     *
     * @param ruleFile 规则文件
     * @return 解析后的规则，失败返回 null
     */
    public Rule loadRuleFile(File ruleFile) {
        String ruleId = ruleFile.getName().replace(".yml", "");
        try {
            FileConfiguration ruleConfig = YamlConfiguration.loadConfiguration(ruleFile);
            return parseRule(ruleId, ruleConfig);
        } catch (Exception e) {
            plugin.getLogger().warning("加载规则文件 " + ruleFile.getName() + " 时出错: " + e.getMessage());
            return null;
        }
    }

    /**
     * 获取规则文件夹
     */
    public File getRulesFolder() {
        return rulesFolder;
    }

    /**
     * 获取规则文件
     *
     * @param ruleId 规则ID
     * @return 规则文件
     */
    public File getRuleFile(String ruleId) {
        return new File(rulesFolder, ruleId + ".yml");
    }

    /**
     * 删除规则文件
     *
     * @param ruleId 规则ID
     * @return 是否删除成功
     */
    public boolean deleteRuleFile(String ruleId) {
        File ruleFile = getRuleFile(ruleId);
        if (ruleFile.exists()) {
            return ruleFile.delete();
        }
        return false;
    }

    /**
     * 保存规则到文件
     *
     * @param ruleId 规则ID
     * @param content 文件内容
     * @return 是否保存成功
     */
    public boolean saveRuleFile(String ruleId, String content) {
        File ruleFile = getRuleFile(ruleId);
        try {
            Files.write(ruleFile.toPath(), content.getBytes());
            return true;
        } catch (IOException e) {
            plugin.getLogger().warning("保存规则文件失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 解析单条规则（支持 ConfigurationSection 和 FileConfiguration）
     */
    private Rule parseRule(String ruleId, ConfigurationSection section) {
        String name = section.getString("name", ruleId);
        boolean enabled = section.getBoolean("enabled", true);
        int cooldown = section.getInt("cooldown", 0);

        // 解析条件
        List<Condition> conditions = parseConditions(section.getConfigurationSection("conditions"));

        // 解析动作
        List<Action> actions = parseActions(section.getConfigurationSection("actions"));

        Rule rule = new Rule(ruleId, name, conditions, actions, cooldown, enabled);

        // 解析计时器配置
        RuleTimer ruleTimer = parseTimer(section.getConfigurationSection("timer"), conditions);
        if (ruleTimer != null) {
            rule.setRuleTimer(ruleTimer);
        }

        return rule;
    }

    /**
     * 解析计时器配置
     */
    private RuleTimer parseTimer(ConfigurationSection timerSection, List<Condition> conditions) {
        if (timerSection == null || conditions.isEmpty()) {
            return null;
        }

        RuleTimer ruleTimer = new RuleTimer();
        boolean hasTimer = false;

        // 支持两种配置方式：
        // 1. 全局计时器：timer: 100（所有条件都需要持续100tick）
        // 2. 条件级计时器：timer.behavior.sprinting: 50

        // 方式1：全局计时器
        if (timerSection.isInt("global") || timerSection.isString("global")) {
            int globalTicks = timerSection.getInt("global", 0);
            if (globalTicks > 0) {
                for (Condition condition : conditions) {
                    ruleTimer.addConditionTimer(new ConditionTimer(condition, globalTicks));
                }
                hasTimer = true;
            }
        }

        // 方式2：按条件类型设置计时器
        for (String key : timerSection.getKeys(false)) {
            if (key.equals("global")) continue;

            int ticks = timerSection.getInt(key, 0);
            if (ticks <= 0) continue;

            // 查找匹配的条件
            for (Condition condition : conditions) {
                String conditionType = condition.getType().toLowerCase();
                if (conditionType.contains(key.toLowerCase())) {
                    ruleTimer.addConditionTimer(new ConditionTimer(condition, ticks));
                    hasTimer = true;
                    break;
                }
            }
        }

        return hasTimer ? ruleTimer : null;
    }

    /**
     * 解析条件列表
     */
    private List<Condition> parseConditions(ConfigurationSection section) {
        List<Condition> conditions = new ArrayList<>();
        if (section == null) {
            return conditions;
        }

        // 行为条件
        List<String> behaviors = section.getStringList("behavior");
        for (String behavior : behaviors) {
            try {
                BehaviorCondition.BehaviorType type = BehaviorCondition.BehaviorType.valueOf(behavior.toUpperCase());
                conditions.add(new BehaviorCondition(type));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("未知的行为类型: " + behavior);
            }
        }

        // 物品条件
        ConfigurationSection itemsSection = section.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String slotName : itemsSection.getKeys(false)) {
                try {
                    ItemCondition.ItemSlot slot = ItemCondition.ItemSlot.valueOf(slotName.toUpperCase());
                    String materialName = itemsSection.getString(slotName + ".material");
                    String displayName = itemsSection.getString(slotName + ".name");
                    if (materialName != null) {
                        Material material = Material.valueOf(materialName.toUpperCase());
                        if (displayName != null) {
                            conditions.add(new ItemCondition(slot, material, displayName));
                        } else {
                            conditions.add(new ItemCondition(slot, material));
                        }
                    }
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("物品条件解析错误: " + e.getMessage());
                }
            }
        }

        // 状态条件
        ConfigurationSection statusSection = section.getConfigurationSection("status");
        if (statusSection != null) {
            // 生命值（支持比较运算符）
            if (statusSection.contains("health")) {
                String healthStr = statusSection.getString("health");
                parseNumericCondition(healthStr, StatusCondition.StatusType.HEALTH, conditions);
            }
            // 饥饿值（支持比较运算符）
            if (statusSection.contains("hunger")) {
                String hungerStr = statusSection.getString("hunger");
                parseNumericCondition(hungerStr, StatusCondition.StatusType.HUNGER, conditions);
            }
            // 经验等级
            if (statusSection.contains("experience")) {
                String expStr = statusSection.getString("experience");
                parseNumericCondition(expStr, StatusCondition.StatusType.EXPERIENCE, conditions);
            }
            // 所在世界
            if (statusSection.contains("world")) {
                String world = statusSection.getString("world");
                conditions.add(new StatusCondition(StatusCondition.StatusType.WORLD, world));
            }
            // 权限
            if (statusSection.contains("permission")) {
                String permission = statusSection.getString("permission");
                conditions.add(new StatusCondition(StatusCondition.StatusType.PERMISSION, permission));
            }
            // 游戏模式
            if (statusSection.contains("gamemode")) {
                String gamemode = statusSection.getString("gamemode");
                conditions.add(new StatusCondition(StatusCondition.StatusType.GAME_MODE, gamemode));
            }
            // 药水效果
            List<String> potions = statusSection.getStringList("potion");
            for (String potion : potions) {
                PotionEffectType effectType = PotionEffectType.getByName(potion.toUpperCase());
                if (effectType != null) {
                    conditions.add(new StatusCondition(effectType));
                } else {
                    plugin.getLogger().warning("未知的药水效果: " + potion);
                }
            }
        }

        // 伤害条件
        List<String> damages = section.getStringList("damage");
        for (String damage : damages) {
            try {
                DamageCondition.DamageType type = DamageCondition.DamageType.valueOf(damage.toUpperCase());
                conditions.add(new DamageCondition(type));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("未知的伤害类型: " + damage);
            }
        }

        // 位置条件
        ConfigurationSection locationSection = section.getConfigurationSection("location");
        if (locationSection != null) {
            // 高度
            if (locationSection.contains("height")) {
                String heightStr = locationSection.getString("height");
                parseLocationHeight(heightStr, conditions);
            }
            // 生物群系
            if (locationSection.contains("biome")) {
                String biome = locationSection.getString("biome");
                conditions.add(new LocationCondition(LocationCondition.LocationType.BIOME, biome));
            }
            // 在水中
            if (locationSection.getBoolean("in_water", false)) {
                conditions.add(new LocationCondition(LocationCondition.LocationType.IN_WATER));
            }
            // 在岩浆中
            if (locationSection.getBoolean("in_lava", false)) {
                conditions.add(new LocationCondition(LocationCondition.LocationType.IN_LAVA));
            }
            // 在地面上
            if (locationSection.getBoolean("on_ground", false)) {
                conditions.add(new LocationCondition(LocationCondition.LocationType.ON_GROUND));
            }
            // 在洞穴中
            if (locationSection.getBoolean("in_cave", false)) {
                conditions.add(new LocationCondition(LocationCondition.LocationType.IN_CAVE));
            }
            // 在下界
            if (locationSection.getBoolean("in_nether", false)) {
                conditions.add(new LocationCondition(LocationCondition.LocationType.IN_NETHER));
            }
            // 在末地
            if (locationSection.getBoolean("in_end", false)) {
                conditions.add(new LocationCondition(LocationCondition.LocationType.IN_END));
            }
        }

        // 时间条件
        List<String> times = section.getStringList("time");
        for (String time : times) {
            try {
                TimeCondition.TimeType type = TimeCondition.TimeType.valueOf(time.toUpperCase());
                conditions.add(new TimeCondition(type));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("未知的时间类型: " + time);
            }
        }

        // 目标条件
        ConfigurationSection targetSection = section.getConfigurationSection("target");
        if (targetSection != null) {
            if (targetSection.getBoolean("looking_at_player", false)) {
                conditions.add(new TargetCondition(TargetCondition.TargetType.LOOKING_AT_PLAYER));
            }
            if (targetSection.getBoolean("looking_at_mob", false)) {
                conditions.add(new TargetCondition(TargetCondition.TargetType.LOOKING_AT_MOB));
            }
            if (targetSection.getBoolean("looking_at_block", false)) {
                conditions.add(new TargetCondition(TargetCondition.TargetType.LOOKING_AT_BLOCK));
            }
        }

        // 交互条件
        List<String> interacts = section.getStringList("interact");
        for (String interact : interacts) {
            try {
                InteractCondition.InteractType type = InteractCondition.InteractType.valueOf(interact.toUpperCase());
                conditions.add(new InteractCondition(type));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("未知的交互类型: " + interact);
            }
        }

        return conditions;
    }

    /**
     * 解析数值型条件（支持 > < >= <= 前缀）
     */
    private void parseNumericCondition(String valueStr, StatusCondition.StatusType statusType, List<Condition> conditions) {
        if (valueStr == null || valueStr.isEmpty()) return;
        valueStr = valueStr.trim();

        StatusCondition.CompareType compareType = StatusCondition.CompareType.EQUAL;
        double value;

        if (valueStr.startsWith(">=")) {
            compareType = StatusCondition.CompareType.GREATER_EQUAL;
            value = Double.parseDouble(valueStr.substring(2).trim());
        } else if (valueStr.startsWith("<=")) {
            compareType = StatusCondition.CompareType.LESS_EQUAL;
            value = Double.parseDouble(valueStr.substring(2).trim());
        } else if (valueStr.startsWith(">")) {
            compareType = StatusCondition.CompareType.GREATER;
            value = Double.parseDouble(valueStr.substring(1).trim());
        } else if (valueStr.startsWith("<")) {
            compareType = StatusCondition.CompareType.LESS;
            value = Double.parseDouble(valueStr.substring(1).trim());
        } else if (valueStr.startsWith("!=")) {
            compareType = StatusCondition.CompareType.NOT_EQUAL;
            value = Double.parseDouble(valueStr.substring(2).trim());
        } else {
            value = Double.parseDouble(valueStr);
        }

        conditions.add(new StatusCondition(statusType, compareType, value));
    }

    /**
     * 解析位置高度条件
     */
    private void parseLocationHeight(String heightStr, List<Condition> conditions) {
        if (heightStr == null || heightStr.isEmpty()) return;
        heightStr = heightStr.trim();

        LocationCondition.CompareType compareType = LocationCondition.CompareType.EQUAL;
        double value;

        if (heightStr.startsWith(">=")) {
            compareType = LocationCondition.CompareType.GREATER_EQUAL;
            value = Double.parseDouble(heightStr.substring(2).trim());
        } else if (heightStr.startsWith("<=")) {
            compareType = LocationCondition.CompareType.LESS_EQUAL;
            value = Double.parseDouble(heightStr.substring(2).trim());
        } else if (heightStr.startsWith(">")) {
            compareType = LocationCondition.CompareType.GREATER;
            value = Double.parseDouble(heightStr.substring(1).trim());
        } else if (heightStr.startsWith("<")) {
            compareType = LocationCondition.CompareType.LESS;
            value = Double.parseDouble(heightStr.substring(1).trim());
        } else {
            value = Double.parseDouble(heightStr);
        }

        conditions.add(new LocationCondition(LocationCondition.LocationType.HEIGHT, compareType, value));
    }

    /**
     * 解析动作列表
     */
    private List<Action> parseActions(ConfigurationSection section) {
        List<Action> actions = new ArrayList<>();
        if (section == null) {
            return actions;
        }

        // 传送动作
        ConfigurationSection teleportSection = section.getConfigurationSection("teleport");
        if (teleportSection != null) {
            String targetPlayer = teleportSection.getString("player");
            if (targetPlayer != null) {
                actions.add(new TeleportAction(targetPlayer));
            } else {
                double x = teleportSection.getDouble("x", 0);
                double y = teleportSection.getDouble("y", 0);
                double z = teleportSection.getDouble("z", 0);
                boolean relative = teleportSection.getBoolean("relative", false);
                String worldName = teleportSection.getString("world");
                float yaw = (float) teleportSection.getDouble("yaw", 0);
                float pitch = (float) teleportSection.getDouble("pitch", 0);
                if (worldName != null || yaw != 0 || pitch != 0) {
                    actions.add(new TeleportAction(x, y, z, relative, worldName, yaw, pitch));
                } else {
                    actions.add(new TeleportAction(x, y, z, relative));
                }
            }
        }

        // 召唤实体
        List<String> spawnEntities = section.getStringList("spawn");
        for (String entity : spawnEntities) {
            try {
                EntityType type = EntityType.valueOf(entity.toUpperCase());
                actions.add(new SpawnEntityAction(type));
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("未知的实体类型: " + entity);
            }
        }

        // 给予物品
        ConfigurationSection giveSection = section.getConfigurationSection("give");
        if (giveSection != null) {
            for (String itemKey : giveSection.getKeys(false)) {
                ConfigurationSection itemSection = giveSection.getConfigurationSection(itemKey);
                if (itemSection != null) {
                    String materialName = itemSection.getString("material");
                    int amount = itemSection.getInt("amount", 1);
                    String displayName = itemSection.getString("name");
                    List<String> lore = itemSection.getStringList("lore");
                    if (materialName != null) {
                        Material material = Material.valueOf(materialName.toUpperCase());
                        actions.add(new GiveItemAction(material, amount, displayName, lore));
                    }
                }
            }
        }

        // 药水效果
        ConfigurationSection potionSection = section.getConfigurationSection("potion");
        if (potionSection != null) {
            for (String effectKey : potionSection.getKeys(false)) {
                ConfigurationSection effectSection = potionSection.getConfigurationSection(effectKey);
                if (effectSection != null) {
                    PotionEffectType type = PotionEffectType.getByName(effectKey.toUpperCase());
                    if (type != null) {
                        int duration = effectSection.getInt("duration", 200);
                        int level = effectSection.getInt("level", 0);
                        boolean ambient = effectSection.getBoolean("ambient", false);
                        boolean particles = effectSection.getBoolean("particles", true);
                        boolean icon = effectSection.getBoolean("icon", true);
                        boolean remove = effectSection.getBoolean("remove", false);
                        boolean overwrite = effectSection.getBoolean("overwrite", true);
                        if (remove) {
                            actions.add(PotionEffectAction.removeEffect(type));
                        } else {
                            actions.add(new PotionEffectAction(type, duration, level, ambient, particles, icon, false, overwrite));
                        }
                    }
                }
            }
        }

        // 清除所有药水效果
        if (section.getBoolean("clear_potion", false)) {
            actions.add(PotionEffectAction.clearAllEffects());
        }

        // 执行命令
        List<String> commands = section.getStringList("commands");
        for (String command : commands) {
            actions.add(new CommandAction(command));
        }

        // 以玩家身份执行命令
        List<String> playerCommands = section.getStringList("player_commands");
        for (String command : playerCommands) {
            actions.add(new CommandAction(command, CommandAction.ExecutorType.PLAYER));
        }

        // 发送消息
        List<String> messages = section.getStringList("messages");
        for (String message : messages) {
            actions.add(new MessageAction(message));
        }

        // 发送标题
        List<String> titles = section.getStringList("titles");
        for (String title : titles) {
            actions.add(new MessageAction(title, MessageAction.MessageType.TITLE));
        }

        // 发送副标题
        List<String> subtitles = section.getStringList("subtitles");
        for (String subtitle : subtitles) {
            actions.add(new MessageAction(subtitle, MessageAction.MessageType.SUBTITLE));
        }

        // 发送动作栏消息
        List<String> actionBars = section.getStringList("action_bars");
        for (String actionBar : actionBars) {
            actions.add(new MessageAction(actionBar, MessageAction.MessageType.ACTION_BAR));
        }

        // 广播消息
        List<String> broadcasts = section.getStringList("broadcasts");
        for (String broadcast : broadcasts) {
            actions.add(new MessageAction(broadcast, MessageAction.MessageType.BROADCAST));
        }

        // 治疗
        ConfigurationSection healSection = section.getConfigurationSection("heal");
        if (healSection != null) {
            double amount = healSection.getDouble("amount", 4);
            boolean percentage = healSection.getBoolean("percentage", false);
            actions.add(new HealAction(amount, percentage));
        }

        // 伤害
        ConfigurationSection damageActionSection = section.getConfigurationSection("damage_action");
        if (damageActionSection != null) {
            double amount = damageActionSection.getDouble("amount", 2);
            boolean ignoreArmor = damageActionSection.getBoolean("ignore_armor", false);
            actions.add(new DamageAction(amount, ignoreArmor));
        }

        // 爆炸
        ConfigurationSection explosionSection = section.getConfigurationSection("explosion");
        if (explosionSection != null) {
            float power = (float) explosionSection.getDouble("power", 2.0);
            boolean setFire = explosionSection.getBoolean("set_fire", false);
            boolean breakBlocks = explosionSection.getBoolean("break_blocks", false);
            actions.add(new ExplosionAction(power, setFire, breakBlocks));
        }

        // 闪电
        ConfigurationSection lightningSection = section.getConfigurationSection("lightning");
        if (lightningSection != null) {
            boolean effectOnly = lightningSection.getBoolean("effect_only", false);
            actions.add(new LightningAction(effectOnly));
        }

        // 音效
        ConfigurationSection soundSection = section.getConfigurationSection("sound");
        if (soundSection != null) {
            String soundName = soundSection.getString("name");
            float volume = (float) soundSection.getDouble("volume", 1.0);
            float pitch = (float) soundSection.getDouble("pitch", 1.0);
            boolean global = soundSection.getBoolean("global", false);
            boolean playAtLocation = soundSection.getBoolean("play_at_location", false);
            String categoryStr = soundSection.getString("category");
            SoundCategory category = null;
            if (categoryStr != null) {
                try {
                    category = SoundCategory.valueOf(categoryStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("未知的音效分类: " + categoryStr);
                }
            }
            if (soundName != null) {
                try {
                    Sound sound = Sound.valueOf(soundName.toUpperCase());
                    actions.add(new SoundAction(sound, volume, pitch, global, category, playAtLocation));
                } catch (IllegalArgumentException e) {
                    actions.add(new SoundAction(soundName, volume, pitch, global, category, playAtLocation));
                }
            }
        }

        // 粒子效果
        ConfigurationSection particleSection = section.getConfigurationSection("particle");
        if (particleSection != null) {
            String particleName = particleSection.getString("name");
            int count = particleSection.getInt("count", 10);
            double offsetX = particleSection.getDouble("offset_x", 0.5);
            double offsetY = particleSection.getDouble("offset_y", 0.5);
            double offsetZ = particleSection.getDouble("offset_z", 0.5);
            double extra = particleSection.getDouble("extra", 0.0);
            boolean force = particleSection.getBoolean("force", false);
            double relX = particleSection.getDouble("relative_x", 0);
            double relY = particleSection.getDouble("relative_y", 1);
            double relZ = particleSection.getDouble("relative_z", 0);
            if (particleName != null) {
                try {
                    Particle particle = Particle.valueOf(particleName.toUpperCase());
                    actions.add(new ParticleAction(particle, count, offsetX, offsetY, offsetZ, extra, force, relX, relY, relZ));
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("未知的粒子类型: " + particleName);
                }
            }
        }

        return actions;
    }
}
