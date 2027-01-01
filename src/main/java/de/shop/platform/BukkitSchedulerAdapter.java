package de.shop.platform;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.CompletableFuture;

/** Spigot / Paper / Purpur: one main thread, plain BukkitScheduler. */
public final class BukkitSchedulerAdapter implements SchedulerAdapter {

    private final Plugin plugin;

    public BukkitSchedulerAdapter(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isFolia() { return false; }

    private static TaskHandle wrap(BukkitTask task) {
        return task::cancel;
    }

    @Override
    public TaskHandle runGlobal(Runnable task) {
        return wrap(Bukkit.getScheduler().runTask(plugin, task));
    }

    @Override
    public TaskHandle runGlobalLater(Runnable task, long delayTicks) {
        return wrap(Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks));
    }

    @Override
    public TaskHandle runGlobalTimer(Runnable task, long delayTicks, long periodTicks) {
        return wrap(Bukkit.getScheduler().runTaskTimer(plugin, task, delayTicks, periodTicks));
    }

    @Override
    public void runAsync(Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }

    @Override
    public void runAtLocation(Location location, Runnable task) {
        runOnMainThread(task);
    }

    @Override
    public void runOnEntity(Entity entity, Runnable task, Runnable retired) {
        runOnMainThread(task);
    }

    @Override
    public void runOnEntityLater(Entity entity, Runnable task, Runnable retired, long delayTicks) {
        if (delayTicks <= 1) Bukkit.getScheduler().runTask(plugin, task);
        else Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks);
    }

    private void runOnMainThread(Runnable task) {
        if (Bukkit.isPrimaryThread()) task.run();
        else Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public CompletableFuture<Boolean> teleport(Entity entity, Location target) {
        if (Bukkit.isPrimaryThread()) {
            return CompletableFuture.completedFuture(entity.teleport(target));
        }
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        Bukkit.getScheduler().runTask(plugin, () -> {
            try { future.complete(entity.teleport(target)); }
            catch (Throwable t) { future.completeExceptionally(t); }
        });
        return future;
    }

    @Override
    public boolean isOwned(Entity entity) { return Bukkit.isPrimaryThread(); }

    @Override
    public void cancelAll() {
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
