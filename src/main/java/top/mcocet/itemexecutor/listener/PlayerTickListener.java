package top.mcocet.itemexecutor.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import top.mcocet.itemexecutor.ItemExecutor;
import top.mcocet.itemexecutor.condition.DamageCondition;
import top.mcocet.itemexecutor.condition.InteractCondition;
import top.mcocet.itemexecutor.rule.RuleManager;
import top.mcocet.itemexecutor.scheduler.SchedulerAdapter;

/**
 * 玩家 tick 监听器：定期检测所有在线玩家是否满足规则条件
 * 兼容 Bukkit/Spigot 和 Folia 的调度系统
 * 同时注册 DamageCondition 和 InteractCondition 的事件监听
 */
public class PlayerTickListener implements Listener {

    private final ItemExecutor plugin;
    private final RuleManager ruleManager;
    private final SchedulerAdapter scheduler;
    private Object checkTask;
    private PacketInteractListener packetInteractListener;

    public PlayerTickListener(ItemExecutor plugin, RuleManager ruleManager) {
        this.plugin = plugin;
        this.ruleManager = ruleManager;
        this.scheduler = new SchedulerAdapter(plugin);
    }

    /**
     * 启动定时检测任务
     */
    public void start() {
        // 注册事件监听
        Bukkit.getPluginManager().registerEvents(this, plugin);
        // 注册伤害条件事件监听
        Bukkit.getPluginManager().registerEvents(new DamageCondition(DamageCondition.DamageType.ANY), plugin);
        // 注册交互条件事件监听（Bukkit 事件作为回退）
        Bukkit.getPluginManager().registerEvents(new InteractCondition(InteractCondition.InteractType.CLICK_ANY), plugin);
        // 尝试注册 ProtocolLib 数据包监听
        packetInteractListener = new PacketInteractListener(plugin);
        packetInteractListener.register();
        if (packetInteractListener.isProtocolLibAvailable()) {
            InteractCondition.setUsePacketListener(true);
        }
        // 启动定时检测任务（每 tick 执行一次）
        // Folia 要求 delay >= 1，所以使用 1L 而不是 0L
        checkTask = scheduler.runGlobalTimer(() -> ruleManager.checkAllPlayers(), 1L, 1L);
    }

    /**
     * 停止定时检测任务
     */
    public void stop() {
        if (checkTask != null) {
            scheduler.cancelGlobalTimer(checkTask);
            checkTask = null;
        }
        if (packetInteractListener != null) {
            packetInteractListener.unregister();
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // 玩家加入时可以进行一些初始化操作
        plugin.getLogger().info("玩家 " + event.getPlayer().getName() + " 加入，开始为其检测规则条件");
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // 玩家退出时清理相关状态
        DamageCondition.clearPlayerRecord(event.getPlayer().getUniqueId());
        InteractCondition.clearPlayerRecord(event.getPlayer().getUniqueId());
        // 清理规则计时器数据
        ruleManager.clearPlayerTimers(event.getPlayer());
    }
}
