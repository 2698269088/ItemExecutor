package top.mcocet.itemexecutor.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.function.Consumer;

/**
 * 调度器适配器：兼容 Bukkit/Spigot 和 Folia 的调度系统
 * Folia 使用区域调度器（Region Scheduler），Bukkit 使用传统任务调度
 */
public class SchedulerAdapter {

    private final JavaPlugin plugin;
    private final boolean isFolia;

    public SchedulerAdapter(JavaPlugin plugin) {
        this.plugin = plugin;
        this.isFolia = detectFolia();
    }

    /**
     * 检测是否运行在 Folia 环境下
     */
    private boolean detectFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * 是否运行在 Folia 环境下
     */
    public boolean isFolia() {
        return isFolia;
    }

    /**
     * 运行全局定时任务
     * 在 Bukkit 中使用 runTaskTimer
     * 在 Folia 中使用 Global Region Scheduler
     */
    public Object runGlobalTimer(Runnable task, long delay, long period) {
        if (isFolia) {
            return runFoliaGlobalTimer(task, delay, period);
        } else {
            BukkitRunnable runnable = new BukkitRunnable() {
                @Override
                public void run() {
                    task.run();
                }
            };
            return runnable.runTaskTimer(plugin, delay, period);
        }
    }

    /**
     * 取消全局定时任务
     */
    public void cancelGlobalTimer(Object task) {
        if (task == null) return;
        if (isFolia) {
            cancelFoliaGlobalTimer(task);
        } else {
            if (task instanceof BukkitTask) {
                ((BukkitTask) task).cancel();
            }
        }
    }

    /**
     * 在玩家所在区域执行延迟任务
     * 在 Folia 中使用玩家区域调度器，在 Bukkit 中使用普通调度器
     */
    public void runPlayerTask(Player player, Runnable task) {
        if (isFolia) {
            runFoliaPlayerTask(player, task);
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    /**
     * 在主线程执行延迟任务
     */
    public void runTask(Runnable task) {
        if (isFolia) {
            runFoliaGlobalTask(task);
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    /**
     * 在主线程执行延迟任务
     */
    public void runTaskLater(Runnable task, long delay) {
        if (isFolia) {
            runFoliaGlobalTaskLater(task, delay);
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, task, delay);
        }
    }

    // ========== Folia 特定方法 ==========

    private Object runFoliaGlobalTimer(Runnable task, long delay, long period) {
        try {
            Object scheduler = Bukkit.class.getMethod("getGlobalRegionScheduler").invoke(null);
            // Folia: scheduler.runAtFixedRate(plugin, task -> { ... }, delay, period)
            // 注意：参数类型是 Plugin.class 而不是 JavaPlugin.class，Consumer<ScheduledTask>
            Class<?> pluginClass = Class.forName("org.bukkit.plugin.Plugin");
            Class<?> scheduledTaskClass = Class.forName("io.papermc.paper.threadedregions.scheduler.ScheduledTask");
            return scheduler.getClass().getMethod("runAtFixedRate", pluginClass, Consumer.class, long.class, long.class)
                    .invoke(scheduler, plugin, (Consumer<?>) (t) -> task.run(), delay, period);
        } catch (Exception e) {
            plugin.getLogger().warning("Folia 全局定时任务创建失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private void cancelFoliaGlobalTimer(Object task) {
        try {
            task.getClass().getMethod("cancel").invoke(task);
        } catch (Exception e) {
            plugin.getLogger().warning("Folia 定时任务取消失败: " + e.getMessage());
        }
    }

    private void runFoliaPlayerTask(Player player, Runnable task) {
        try {
            Object scheduler = player.getClass().getMethod("getScheduler").invoke(player);
            Class<?> pluginClass = Class.forName("org.bukkit.plugin.Plugin");
            scheduler.getClass().getMethod("run", pluginClass, Consumer.class, Runnable.class)
                    .invoke(scheduler, plugin, (Consumer<?>) (t) -> task.run(), null);
        } catch (Exception e) {
            plugin.getLogger().warning("Folia 玩家任务创建失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void runFoliaGlobalTask(Runnable task) {
        try {
            Object scheduler = Bukkit.class.getMethod("getGlobalRegionScheduler").invoke(null);
            Class<?> pluginClass = Class.forName("org.bukkit.plugin.Plugin");
            scheduler.getClass().getMethod("run", pluginClass, Consumer.class)
                    .invoke(scheduler, plugin, (Consumer<?>) (t) -> task.run());
        } catch (Exception e) {
            plugin.getLogger().warning("Folia 全局任务创建失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void runFoliaGlobalTaskLater(Runnable task, long delay) {
        try {
            Object scheduler = Bukkit.class.getMethod("getGlobalRegionScheduler").invoke(null);
            Class<?> pluginClass = Class.forName("org.bukkit.plugin.Plugin");
            scheduler.getClass().getMethod("runDelayed", pluginClass, Consumer.class, long.class)
                    .invoke(scheduler, plugin, (Consumer<?>) (t) -> task.run(), delay);
        } catch (Exception e) {
            plugin.getLogger().warning("Folia 延迟任务创建失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
