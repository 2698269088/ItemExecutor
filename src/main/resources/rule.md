# ItemExecutor 规则配置文档

## 概述

用于实现自定义物品交互逻辑。

每个规则都是一个独立的 `.yml` 文件，存放在插件配置目录下的 `rules/` 文件夹中。**文件名即为规则ID**（不含 `.yml` 后缀）。

## 文件结构

```
plugins/ItemExecutor/
├── config.yml          # 主配置文件
├── rule.md             # 本文档（每次加载自动释放）
└── rules/              # 规则文件夹
    ├── example_sprint_speed.yml
    ├── my_custom_rule.yml
    └── ...
```

## 规则文件格式

每个规则文件包含以下基本结构：

```yaml
name: "规则显示名称"
enabled: true        # 是否启用
cooldown: 100        # 冷却时间（tick），20 tick = 1秒，0表示无冷却

conditions:          # 条件列表（需全部满足）
  behavior:          # 行为条件
    - SPRINTING
  items:             # 物品条件
    main_hand:
      material: DIAMOND_SWORD
      name: "&6自定义名称"  # 可选
  status:            # 状态条件
    health: 10
    world: "world"

actions:             # 动作列表（条件满足时依次执行）
  teleport:          # 传送
    x: 0
    y: 64
    z: 0
    relative: false
  spawn:             # 召唤实体
    - WOLF
  give:              # 给予物品
    item1:
      material: GOLDEN_APPLE
      amount: 1
      name: "&6金苹果"
      lore:
        - "&7第一行描述"
        - "&7第二行描述"
  potion:            # 药水效果
    SPEED:
      duration: 100
      level: 1
  commands:          # 执行命令
    - "say %player% 触发了规则"
  messages:          # 发送消息
    - "&a规则已触发！"
```

## 条件（Conditions）

### 行为条件（behavior）

检测玩家当前的行为状态：

| 值 | 说明 |
|---|---|
| `SPRINTING` | 奔跑 |
| `JUMPING` | 跳跃 |
| `SWIMMING` | 游泳 |
| `SNEAKING` | 潜行 |
| `FLYING` | 飞行 |
| `GLIDING` | 滑翔（鞘翅） |
| `RIDING` | 骑乘 |
| `SLEEPING` | 睡觉 |

示例：
```yaml
conditions:
  behavior:
    - SPRINTING
    - JUMPING
```

### 物品条件（items）

检测玩家手持或装备的物品：

| 槽位 | 说明 |
|---|---|
| `main_hand` | 主手 |
| `off_hand` | 副手 |
| `helmet` | 头盔 |
| `chestplate` | 胸甲 |
| `leggings` | 护腿 |
| `boots` | 靴子 |

示例：
```yaml
conditions:
  items:
    main_hand:
      material: DIAMOND_SWORD
      name: "&6神剑"  # 可选，留空则不检测名称
    helmet:
      material: DIAMOND_HELMET
```

### 状态条件（status）

检测玩家的各种状态：

| 属性 | 说明 | 示例 |
|---|---|---|
| 属性 | 说明 | 示例 |
|---|---|---|
| `health` | 生命值 | `health: 10` 或 `health: "<=4"` |
| `hunger` | 饥饿值 | `hunger: 10` 或 `hunger: "<6"` |
| `experience` | 经验等级 | `experience: ">=10"` |
| `world` | 所在世界 | `world: "world"` |
| `permission` | 权限 | `permission: "itemexecutor.admin"` |
| `gamemode` | 游戏模式 | `gamemode: "CREATIVE"` |
| `potion` | 药水效果列表 | `potion: [SPEED, JUMP]` |

支持比较运算符：`>`, `<`, `>=`, `<=`, `!=`

示例：
```yaml
conditions:
  status:
    health: "<=4"      # 生命值小于等于4
    hunger: ">6"       # 饥饿值大于6
    experience: ">=10" # 经验等级大于等于10
    world: "world_nether"
    potion:
      - SPEED
```

### 伤害条件（damage）

检测玩家是否受到伤害：

| 值 | 说明 |
|---|---|
| `ANY` | 受到任何伤害 |
| `BY_PLAYER` | 被玩家伤害 |
| `BY_ENTITY` | 被实体伤害 |
| `BY_MOB` | 被怪物伤害 |
| `BY_PROJECTILE` | 被弹射物伤害 |
| `FALL` | 跌落伤害 |
| `FIRE` | 火焰伤害 |
| `DROWNING` | 溺水伤害 |
| `STARVATION` | 饥饿伤害 |
| `VOID` | 虚空伤害 |
| `KILLED` | 被击杀 |
| `KILLED_BY_PLAYER` | 被玩家击杀 |

示例：
```yaml
conditions:
  damage:
    - BY_PLAYER
    - FALL
```

### 位置条件（location）

检测玩家的位置信息：

| 属性 | 说明 | 示例 |
|---|---|---|
| `height` | 高度 | `height: ">100"` 或 `height: "<30"` |
| `biome` | 生物群系 | `biome: "PLAINS"` |
| `in_water` | 在水中 | `in_water: true` |
| `in_lava` | 在岩浆中 | `in_lava: true` |
| `on_ground` | 在地面上 | `on_ground: true` |
| `in_cave` | 在洞穴中 | `in_cave: true` |
| `in_nether` | 在下界 | `in_nether: true` |
| `in_end` | 在末地 | `in_end: true` |

示例：
```yaml
conditions:
  location:
    height: ">100"
    in_water: true
    biome: "OCEAN"
```

### 时间条件（time）

检测游戏时间和天气：

| 值 | 说明 |
|---|---|
| `DAY` | 白天 |
| `NIGHT` | 夜晚 |
| `DAWN` | 黎明 |
| `DUSK` | 黄昏 |
| `NOON` | 正午 |
| `MIDNIGHT` | 午夜 |
| `WEATHER_CLEAR` | 晴天 |
| `WEATHER_RAIN` | 雨天 |
| `WEATHER_STORM` | 雷暴 |
| `WEATHER_THUNDER` | 打雷 |

示例：
```yaml
conditions:
  time:
    - NIGHT
    - WEATHER_STORM
```

### 交互条件（interact）

检测玩家的点击交互行为：

| 值 | 说明 |
|---|---|
| `LEFT_CLICK` | 左键点击（方块或空气） |
| `LEFT_CLICK_BLOCK` | 左键点击方块 |
| `LEFT_CLICK_AIR` | 左键点击空气 |
| `RIGHT_CLICK` | 右键点击（方块或空气） |
| `RIGHT_CLICK_BLOCK` | 右键点击方块 |
| `RIGHT_CLICK_AIR` | 右键点击空气 |
| `USE_ITEM` | 使用物品（右键） |
| `CLICK_ANY` | 任意点击 |

示例：
```yaml
conditions:
  interact:
    - RIGHT_CLICK      # 右键点击触发
```

配合物品条件实现"手持特定物品点击触发"：
```yaml
conditions:
  interact:
    - RIGHT_CLICK
  items:
    main_hand:
      material: IRON_BLOCK
```

**注意**：交互条件使用 ProtocolLib 数据包监听（如果安装了 ProtocolLib），比 Bukkit 事件更可靠，不受其他插件取消事件的影响。

### 目标条件（target）

检测玩家视线指向的目标：

| 属性 | 说明 |
|---|---|
| `looking_at_player` | 看向其他玩家 |
| `looking_at_mob` | 看向怪物 |
| `looking_at_block` | 看向方块 |

示例：
```yaml
conditions:
  target:
    looking_at_player: true
    looking_at_mob: true
```

## 动作（Actions）

### 传送（teleport）

```yaml
actions:
  teleport:
    x: 100
    y: 64
    z: 100
    relative: false  # false=绝对坐标，true=相对玩家当前位置
    world: "world"    # 可选，目标世界名称
    yaw: 90           # 可选，水平朝向（0-360）
    pitch: 0          # 可选，垂直朝向（-90~90）
```

或传送到其他玩家：
```yaml
actions:
  teleport:
    player: "Steve"
```

或使用相对坐标：
```yaml
actions:
  teleport:
    x: 0
    y: 10
    z: 0
    relative: true    # 在当前位置基础上偏移 (0, 10, 0)
```

### 召唤实体（spawn）

```yaml
actions:
  spawn:
    - WOLF
    - ZOMBIE
```

常用实体类型：`WOLF`, `ZOMBIE`, `SKELETON`, `CREEPER`, `SPIDER`, `ENDERMAN`, `PIG`, `COW`, `CHICKEN`

### 给予物品（give）

```yaml
actions:
  give:
    apple:
      material: GOLDEN_APPLE
      amount: 1
      name: "&6金苹果"
      lore:
        - "&7第一行"
        - "&7第二行"
    sword:
      material: DIAMOND_SWORD
      amount: 1
```

### 药水效果（potion）

```yaml
actions:
  potion:
    SPEED:           # 药水效果类型
      duration: 200  # 持续时间（tick）
      level: 1       # 等级（0=I级，1=II级）
      ambient: false # 是否为环境效果（信标效果）
      particles: true # 是否显示粒子
      icon: true     # 是否显示图标
      overwrite: true # 是否覆盖已有效果
    JUMP:
      duration: 100
      level: 2
```

移除药水效果：
```yaml
actions:
  potion:
    SPEED:
      remove: true   # 移除该效果
```

清除所有药水效果：
```yaml
actions:
  clear_potion: true
```

常用药水效果：`SPEED`, `JUMP`, `REGENERATION`, `STRENGTH`, `INVISIBILITY`, `WATER_BREATHING`, `NIGHT_VISION`, `FIRE_RESISTANCE`

### 执行命令（commands）

以控制台身份执行命令：
```yaml
actions:
  commands:
    - "say {player} 触发了规则"
    - "give {player} diamond 1"
    - "tp {player} {x} {y} {z}"
```

以玩家身份执行命令：
```yaml
actions:
  player_commands:
    - "home"
    - "spawn"
```

支持的占位符：

| 占位符 | 说明 | 示例 |
|---|---|---|
| `%player%` / `{player}` | 玩家名称 | `Steve` |
| `{displayname}` | 玩家显示名称 | `§6[VIP]Steve` |
| `{uuid}` | 玩家UUID | `550e8400-e29b-41d4-a716-446655440000` |
| `{world}` | 所在世界 | `world` |
| `{x}` / `{y}` / `{z}` | 方块坐标 | `100`, `64`, `200` |
| `{x_precise}` 等 | 精确坐标 | `100.50` |
| `{yaw}` / `{pitch}` | 朝向 | `90.00`, `0.00` |
| `{health}` | 当前生命值 | `20` |
| `{maxhealth}` | 最大生命值 | `20` |
| `{hunger}` | 饥饿值 | `20` |
| `{level}` | 经验等级 | `30` |
| `{exp}` | 经验值 | `0` |
| `{gamemode}` | 游戏模式 | `SURVIVAL` |
| `{ip}` | 玩家IP | `127.0.0.1` |

### 发送消息（messages）

聊天消息：
```yaml
actions:
  messages:
    - "&a你触发了规则！"
    - "&7当前位置: {world} ({x}, {y}, {z})"
```

标题：
```yaml
actions:
  titles:
    - "&6恭喜！"
```

副标题：
```yaml
actions:
  subtitles:
    - "&7你完成了特殊挑战"
```

动作栏：
```yaml
actions:
  action_bars:
    - "&a生命值: {health}/{maxhealth} | 饥饿值: {hunger}"
```

广播（所有玩家可见）：
```yaml
actions:
  broadcasts:
    - "&e玩家 {player} 达成了成就！"
```

支持颜色代码：`&0-&f`, `&k-&r`（对应 Minecraft 颜色代码）

消息中同样支持命令占位符（`{player}`, `{world}`, `{x}`, `{y}`, `{z}`, `{health}` 等）

### 治疗（heal）

```yaml
actions:
  heal:
    amount: 4          # 治疗量
    percentage: false  # 是否为百分比
```

### 伤害（damage_action）

```yaml
actions:
  damage_action:
    amount: 2           # 伤害量
    ignore_armor: false # 是否无视护甲
```

### 爆炸（explosion）

```yaml
actions:
  explosion:
    power: 2.0          # 爆炸威力
    set_fire: false     # 是否点燃
    break_blocks: false # 是否破坏方块
```

### 闪电（lightning）

```yaml
actions:
  lightning:
    effect_only: false  # true=只产生视觉效果
```

### 音效（sound）

```yaml
actions:
  sound:
    name: "ENTITY_PLAYER_LEVELUP"  # 音效名称
    volume: 1.0
    pitch: 1.0
    global: false       # 是否全服播放
    play_at_location: false  # 是否在位置播放（附近玩家都能听到）
    category: "PLAYERS" # 音效分类（MASTER, MUSIC, RECORDS, WEATHER, BLOCKS, HOSTILE, NEUTRAL, PLAYERS, AMBIENT, VOICE）
```

常用音效：`ENTITY_PLAYER_LEVELUP`, `BLOCK_NOTE_BLOCK_PLING`, `ENTITY_GENERIC_EXPLODE`, `BLOCK_ANVIL_LAND`, `ENTITY_ARROW_HIT_PLAYER`

### 粒子效果（particle）

```yaml
actions:
  particle:
    name: "FLAME"       # 粒子类型
    count: 20
    offset_x: 0.3       # X方向偏移范围
    offset_y: 0.3       # Y方向偏移范围
    offset_z: 0.3       # Z方向偏移范围
    extra: 0.05         # 速度/额外数据
    force: false        # 是否强制显示（无视视野距离）
    relative_x: 0       # 相对玩家位置的X偏移
    relative_y: 1       # 相对玩家位置的Y偏移（默认在玩家头部）
    relative_z: 0       # 相对玩家位置的Z偏移
```

常用粒子类型：`FLAME`, `HEART`, `PORTAL`, `SMOKE_NORMAL`, `WATER_DROP`, `CRIT`, `MAGIC_CRIT`, `SPELL_WITCH`, `TOTEM`, `ENCHANTMENT_TABLE`

## 完整示例

### 示例1：手持钻石剑奔跑时获得速度效果

文件名：`sprint_speed.yml`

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

### 示例2：潜行时手持金苹果传送回家

文件名：`sneak_home.yml`

```yaml
name: "潜行回家"
enabled: true
cooldown: 300

conditions:
  behavior:
    - SNEAKING
  items:
    main_hand:
      material: GOLDEN_APPLE
      name: "&6传送苹果"

actions:
  teleport:
    x: 0
    y: 64
    z: 0
    relative: false
  messages:
    - "&b你已传送回家！"
```

### 示例3：低生命值时召唤狼保护

文件名：`low_health_wolf.yml`

```yaml
name: "危急召唤"
enabled: true
cooldown: 600

conditions:
  status:
    health: 4

actions:
  spawn:
    - WOLF
  messages:
    - "&c你的狼伙伴来帮你了！"
```

### 示例4：持续奔跑3秒获得速度加成（计时器）

文件名：`timer_sprint_example.yml`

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

# 计时器：所有条件需要持续满足 60 tick（3秒）
timer:
  global: 60

actions:
  potion:
    SPEED:
      duration: 100
      level: 1
  messages:
    - "&a你保持了3秒的奔跑！获得速度加成！"
  sound:
    name: "ENTITY_PLAYER_LEVELUP"
    volume: 1.0
    pitch: 1.0
```

### 示例5：手持铁块左键点击执行指令

文件名：`iron_block_say.yml`

```yaml
name: "铁块喊话"
enabled: true
cooldown: 20

conditions:
  interact:
    - LEFT_CLICK       # 左键点击触发
  items:
    main_hand:
      material: IRON_BLOCK

actions:
  player_commands:
    - "say 123"
  messages:
    - "&7你拿着铁块喊了一声 123！"
  sound:
    name: "ENTITY_VILLAGER_YES"
    volume: 1.0
    pitch: 1.0
```

### 示例6：手持金锭潜行时执行传送指令

文件名：`gold_ingot_teleport.yml`

```yaml
name: "金锭传送点"
enabled: true
cooldown: 0

conditions:
  behavior:
    - SNEAKING
  items:
    main_hand:
      material: GOLD_INGOT

actions:
  player_commands:
    - "tpsp"
  messages:
    - "&e已执行传送点指令！"
  sound:
    name: "BLOCK_NOTE_BLOCK_PLING"
    volume: 1.0
    pitch: 1.5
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
| `/ie help` | `itemexecutor.admin` | 显示帮助 |

## 注意事项

1. **规则ID** = 文件名（不含 `.yml`）
2. 修改规则文件后，需要使用 `/ie reload-rule <规则名>` 或 `/ie reload` 重新加载
3. `cooldown` 单位为 tick，20 tick = 1秒
4. 所有条件必须**同时满足**才会触发动作
5. 动作会**依次执行**，如果某个动作失败，后续动作仍会继续
6. 物品名称检测区分大小写，支持颜色代码
7. **计时器**：如果配置了 `timer`，条件需要**持续满足**指定时间后才触发（不是瞬间满足）
8. **交互条件**：使用 ProtocolLib 数据包监听（如果已安装），比 Bukkit 事件更可靠
9. **右键点击**：1.9+ 版本右键空气时发送 `USE_ITEM` 数据包，已兼容处理

## 计时器（timer）

计时器用于实现"持续满足条件一段时间后才能触发"的效果。

### 全局计时器

所有条件需要同时持续满足指定时间：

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

# 计时器配置：所有条件需要持续满足 60 tick（3秒）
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

### 按条件类型设置计时器

为特定条件单独设置计时时间：

```yaml
conditions:
  behavior:
    - SPRINTING
  status:
    health: ">=10"
  location:
    height: ">100"

# 只有行为条件需要持续3秒，其他条件瞬间满足即可
timer:
  behavior: 60      # 行为条件需要持续 60 tick
  location: 40     # 位置条件需要持续 40 tick
```

### 计时器工作原理

1. 条件**首次满足**时开始计时
2. 如果条件**中断**（不满足），计时器**重置**
3. 只有条件**持续满足**达到设定时间，才视为"已触发"
4. 计时器只影响条件检测，不影响冷却时间

### 使用场景

- 需要玩家**保持某种状态一段时间**才给予奖励
- 防止误触（如瞬间经过某个区域不会触发）
- 增加挑战性（如持续奔跑5秒才获得加速）

## 指令元禁用系统

在 `config.yml` 中可以配置禁用特定的指令元：

```yaml
meta:
  # 禁用的条件指令元列表
  disabled_conditions:
    - behavior.sleeping
    - damage.void

  # 禁用的动作指令元列表
  disabled_actions:
    - action.explosion.small
    - action.lightning.effect
```

### 禁用条件指令元

被禁用的**条件指令元**在检测时会**默认返回 true**（视为满足条件）。

这意味着如果你禁用了 `behavior.sprinting`，那么所有包含"奔跑"条件的规则都会认为该条件已满足，不再检测玩家是否真的在奔跑。

### 禁用动作指令元

被禁用的**动作指令元**不会执行任何操作。

这意味着如果你禁用了 `action.potion.speed`，那么所有包含"给予速度效果"动作的规则都会跳过该动作。

### 查看所有可用的指令元

使用游戏内指令可以查看所有已注册的指令元：

| 指令 | 说明 |
|---|---|
| `/ie meta list` | 列出所有指令元 |
| `/ie meta list condition` | 列出所有条件指令元 |
| `/ie meta list action` | 列出所有动作指令元 |
| `/ie meta disable <metaId>` | 禁用指定指令元 |
| `/ie meta enable <metaId>` | 启用指定指令元 |
| `/ie meta info <metaId>` | 查看指令元详情 |
