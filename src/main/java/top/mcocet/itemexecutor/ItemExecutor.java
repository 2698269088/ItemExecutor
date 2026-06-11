package top.mcocet.itemexecutor;

import org.bukkit.plugin.java.JavaPlugin;
import top.mcocet.itemexecutor.command.CommandExecutor;
import top.mcocet.itemexecutor.command.CommandTabCompleter;
import top.mcocet.itemexecutor.config.ConfigLoader;
import top.mcocet.itemexecutor.listener.PlayerTickListener;
import top.mcocet.itemexecutor.meta.MetaRegistry;
import top.mcocet.itemexecutor.rule.RuleManager;
import top.mcocet.itemexecutor.scheduler.SchedulerAdapter;

public final class ItemExecutor extends JavaPlugin {

    private static ItemExecutor instance;
    private RuleManager ruleManager;
    private ConfigLoader configLoader;
    private PlayerTickListener tickListener;
    private MetaRegistry metaRegistry;
    private SchedulerAdapter scheduler;

    @Override
    public void onEnable() {
        instance = this;

        // 初始化调度器适配器（检测 Folia 环境）
        scheduler = new SchedulerAdapter(this);
        if (scheduler.isFolia()) {
            getLogger().info("检测到 Folia 环境，使用区域调度器");
        } else {
            getLogger().info("使用传统 Bukkit 调度器");
        }

        // 初始化指令元注册表
        metaRegistry = new MetaRegistry();

        // 初始化规则管理器
        ruleManager = new RuleManager();
        ruleManager.setMetaRegistry(metaRegistry);
        ruleManager.setScheduler(scheduler);

        // 加载配置
        configLoader = new ConfigLoader(this, ruleManager);
        configLoader.load();

        // 注册指令
        getCommand("itemexecutor").setExecutor(new CommandExecutor(this));
        getCommand("itemexecutor").setTabCompleter(new CommandTabCompleter(this));

        // 启动定时检测
        tickListener = new PlayerTickListener(this, ruleManager);
        tickListener.start();

        getLogger().info("ItemExecutor 插件已启用！已加载 " + ruleManager.getRuleCount() + " 条规则");
    }

    @Override
    public void onDisable() {
        // 停止定时检测
        if (tickListener != null) {
            tickListener.stop();
        }

        getLogger().info("ItemExecutor 插件已禁用！");
    }

    public static ItemExecutor getInstance() {
        return instance;
    }

    public RuleManager getRuleManager() {
        return ruleManager;
    }

    public ConfigLoader getConfigLoader() {
        return configLoader;
    }

    public PlayerTickListener getTickListener() {
        return tickListener;
    }

    public MetaRegistry getMetaRegistry() {
        return metaRegistry;
    }

    public SchedulerAdapter getScheduler() {
        return scheduler;
    }
}
