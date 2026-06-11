# ItemExecutor

用于实现自定义玩家行为交互逻辑。通过简单的 YAML 配置文件，你可以创建各种有趣的规则：当玩家满足特定条件时，自动执行一系列动作。

## 功能特性

- **丰富的条件检测**：行为、物品、状态、伤害、位置、时间、交互、目标等
- **多样的执行动作**：传送、药水效果、召唤实体、给予物品、执行命令、播放音效、粒子效果等
- **指令元系统**：每个行为单元都是独立的指令元，支持动态禁用/启用
- **计时器系统**：条件需要持续满足一段时间后才触发，防止误触
- **冷却系统**：每个规则都有独立的冷却时间
- **游戏内管理**：通过指令即可管理规则，无需频繁重启服务器

## 适用版本

- Spigot 1.14+
- Java 8+

## 安装方法

1. 下载插件 JAR 文件
2. 将 JAR 文件放入服务器的 `plugins/` 文件夹
3. 重启服务器或加载插件
4. 插件会自动在 `plugins/ItemExecutor/` 目录下生成配置文件和示例规则

## 快速开始

### 1. 创建规则

规则文件存放在 `plugins/ItemExecutor/rules/` 目录下，每个 `.yml` 文件对应一条规则。

**示例：手持钻石剑奔跑时获得速度加成**

创建文件 `plugins/ItemExecutor/rules/sprint_speed.yml`：

```yaml
name: "奔跑加速"
enabled: true
cooldown: 100

conditions:
  behavior:
    - SPRINTING
  items:
    main_hand:
      material: DIAMOND_SWORD

actions:
  potion:
    SPEED:
      duration: 100
      level: 1
  messages:
    - "&a你感受到了风的力量！"
```

### 2. 加载规则

在游戏中执行：
```
/ie reload
```

或使用更精确的单规则重载：
```
/ie reload-rule sprint_speed
```

### 3. 测试效果

手持钻石剑，按两下 W 开始奔跑，即可获得速度加成！

## 规则配置详解

### 基本结构

```yaml
name: "规则显示名称"        # 规则的友好名称
enabled: true              # 是否启用
cooldown: 100              # 冷却时间（tick），20 tick = 1秒

conditions:                # 条件列表（需全部满足）
  ...

actions:                   # 动作列表（条件满足时依次执行）
  ...
```

### 条件类型

#### 行为条件（behavior）

检测玩家当前的行为状态：

```yaml
conditions:
  behavior:
    - SPRINTING    # 奔跑
    - JUMPING      # 跳跃
    - SWIMMING     # 游泳
    - SNEAKING     # 潜行
    - FLYING       # 飞行
    - GLIDING      # 滑翔（鞘翅）
    - RIDING       # 骑乘
    - SLEEPING     # 睡觉
```

#### 物品条件（items）

检测玩家手持或装备的物品：

```yaml
conditions:
  items:
    main_hand:           # 主手
      material: DIAMOND_SWORD
      name: "&6神剑"     # 可选，留空则不检测名称
    helmet:              # 头盔
      material: DIAMOND_HELMET
```

可用槽位：`main_hand`, `off_hand`, `helmet`, `chestplate`, `leggings`, `boots`

#### 状态条件（status）

```yaml
conditions:
  status:
    health: "<=4"           # 生命值小于等于4
    hunger: ">6"            # 饥饿值大于6
    experience: ">=10"      # 经验等级大于等于10
    world: "world_nether"    # 所在世界
    gamemode: "CREATIVE"     # 游戏模式
    potion:                  # 药水效果列表
      - SPEED
      - JUMP
```

支持比较运算符：`>`, `<`, `>=`, `<=`, `!=`

#### 伤害条件（damage）

```yaml
conditions:
  damage:
    - BY_PLAYER      # 被玩家伤害
    - BY_MOB         # 被怪物伤害
    - FALL           # 跌落伤害
    - FIRE           # 火焰伤害
    - DROWNING       # 溺水伤害
    - KILLED         # 被击杀
```

#### 位置条件（location）

```yaml
conditions:
  location:
    height: ">100"      # 高度大于100
    biome: "OCEAN"      # 生物群系
    in_water: true      # 在水中
    in_lava: true       # 在岩浆中
    on_ground: true     # 在地面上
    in_nether: true     # 在下界
    in_end: true        # 在末地
```

#### 时间条件（time）

```yaml
conditions:
  time:
    - NIGHT           # 夜晚
    - WEATHER_STORM   # 雷暴
```

#### 目标条件（target）

```yaml
conditions:
  target:
    looking_at_player: true   # 看向其他玩家
    looking_at_mob: true      # 看向怪物
    looking_at_block: true    # 看向方块
```

### 动作类型

#### 传送（teleport）

```yaml
actions:
  teleport:
    x: 100
    y: 64
    z: 100
    relative: false     # false=绝对坐标，true=相对坐标
    world: "world"      # 可选，目标世界
    yaw: 90             # 可选，水平朝向
    pitch: 0            # 可选，垂直朝向
```

#### 药水效果（potion）

```yaml
actions:
  potion:
    SPEED:
      duration: 200     # 持续时间（tick）
      level: 1          # 等级（0=I级，1=II级）
      particles: true   # 是否显示粒子
      icon: true        # 是否显示图标
```

#### 执行命令（commands）

```yaml
actions:
  commands:
    - "say {player} 触发了规则"
    - "give {player} diamond 1"
```

支持占位符：`{player}`, `{world}`, `{x}`, `{y}`, `{z}`, `{health}`, `{hunger}`, `{level}` 等

#### 发送消息（messages）

```yaml
actions:
  messages:
    - "&a你触发了规则！"
  titles:
    - "&6恭喜！"
  action_bars:
    - "&7当前生命值: {health}"
  broadcasts:
    - "&e玩家 {player} 达成了成就！"
```

#### 音效（sound）

```yaml
actions:
  sound:
    name: "ENTITY_PLAYER_LEVELUP"
    volume: 1.0
    pitch: 1.0
    global: false       # 是否全服播放
```

#### 粒子效果（particle）

```yaml
actions:
  particle:
    name: "FLAME"
    count: 20
    offset_x: 0.3
    offset_y: 0.3
    offset_z: 0.3
    extra: 0.05
```

### 计时器（timer）

让条件需要持续满足一段时间后才触发：

```yaml
# 所有条件需要持续满足 60 tick（3秒）
timer:
  global: 60
```

或按条件类型设置：

```yaml
timer:
  behavior: 60      # 行为条件需持续 60 tick
  location: 40      # 位置条件需持续 40 tick
```

## 游戏内指令

| 指令 | 权限 | 说明 |
|---|---|---|
| `/ie reload` | `itemexecutor.admin` | 重新加载所有配置和规则 |
| `/ie reload-rule <规则名>` | `itemexecutor.admin` | 重新加载单个规则 |
| `/ie delete-rule <规则名>` | `itemexecutor.admin` | 删除规则 |
| `/ie create-rule <规则名>` | `itemexecutor.admin` | 创建新规则（生成模板文件） |
| `/ie list` | `itemexecutor.admin` | 列出所有规则 |
| `/ie info <规则名>` | `itemexecutor.admin` | 查看规则详情 |
| `/ie toggle <规则名>` | `itemexecutor.admin` | 启用/禁用规则 |
| `/ie meta list` | `itemexecutor.admin` | 列出所有指令元 |
| `/ie meta disable <metaId>` | `itemexecutor.admin` | 禁用指定指令元 |
| `/ie meta enable <metaId>` | `itemexecutor.admin` | 启用指定指令元 |
| `/ie help` | `itemexecutor.admin` | 显示帮助 |

## 指令元系统

每个条件检测和动作执行都是一个独立的指令元。被禁用的条件指令元默认返回 true（视为满足），被禁用的动作指令元不会执行。

在 `config.yml` 中配置禁用：

```yaml
meta:
  disabled_conditions:
    - behavior.sleeping
    - damage.void
  disabled_actions:
    - action.explosion.small
```

## 完整示例

### 海洋祝福

手持海洋之心游泳时获得夜视和水肺：

```yaml
name: "海洋祝福"
enabled: true
cooldown: 300

conditions:
  behavior:
    - SWIMMING
  items:
    main_hand:
      material: HEART_OF_THE_SEA

actions:
  particle:
    name: "VILLAGER_HAPPY"
    count: 30
    relative_y: 0.5
  potion:
    NIGHT_VISION:
      duration: 200
      level: 0
    WATER_BREATHING:
      duration: 200
      level: 0
  messages:
    - "&b你感受到了海洋的庇护！"
```

### 持久奔跑者（带计时器）

持续奔跑 3 秒后才获得速度加成：

```yaml
name: "持久奔跑者"
enabled: true
cooldown: 100

conditions:
  behavior:
    - SPRINTING
  items:
    main_hand:
      material: IRON_SWORD

timer:
  global: 60

actions:
  potion:
    SPEED:
      duration: 100
      level: 1
  messages:
    - "&a你保持了3秒的奔跑！获得速度加成！"
```

## 项目结构

```
ItemExecutor/
├── src/main/java/top/mcocet/itemexecutor/
│   ├── ItemExecutor.java              # 主类
│   ├── action/                        # 动作执行模块
│   │   ├── Action.java
│   │   ├── TeleportAction.java
│   │   ├── PotionEffectAction.java
│   │   └── ...
│   ├── condition/                     # 条件检测模块
│   │   ├── Condition.java
│   │   ├── BehaviorCondition.java
│   │   ├── ItemCondition.java
│   │   └── ...
│   ├── config/                        # 配置加载模块
│   │   └── ConfigLoader.java
│   ├── listener/                      # 事件监听
│   │   └── PlayerTickListener.java
│   ├── meta/                          # 指令元系统
│   │   ├── MetaRegistry.java
│   │   ├── ConditionMeta.java
│   │   └── ActionMeta.java
│   ├── rule/                          # 规则管理
│   │   ├── Rule.java
│   │   └── RuleManager.java
│   └── timer/                         # 计时器系统
│       ├── ConditionTimer.java
│       └── RuleTimer.java
├── src/main/resources/
│   ├── plugin.yml
│   ├── config.yml
│   └── rule.md                        # 详细配置文档
└── pom.xml
```

## 构建方法

```bash
mvn clean package
```

构建后的 JAR 文件位于 `target/` 目录下。

## 许可证

MIT License
