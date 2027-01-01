package de.shop.platform;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.CompletableFuture;

/**
 * Folia: GlobalRegionScheduler, RegionScheduler, EntityScheduler and AsyncScheduler.
 * This class is only ever loaded when {@link Platform#FOLIA} is true.
 */
public final class FoliaSchedulerAdapter implements SchedulerAdapter {

    private final Plugin plugin;

    public FoliaSchedulerAdapter(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean isFolia() { return true; }

    private static TaskHandle wrap(ScheduledTask task) {
        return task == null ? TaskHandle.NOOP : task::cancel;
    }

    @Override
    public TaskHandle runGlobal(Runnable task) {
        return wrap(Bukkit.getGlobalRegionScheduler().run(plugin, t -> task.run()));
    }

    @Override
    public TaskHandle runGlobalLater(Runnable task, long delayTicks) {
        return wrap(Bukkit.getGlobalRegionScheduler().runDelayed(plugin, t -> task.run(), Math.max(1L, delayTicks)));
    }

    @Override
    public TaskHandle runGlobalTimer(Runnable task, long delayTicks, long periodTicks) {
        return wrap(Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, t -> task.run(),
                Math.max(1L, delayTicks), Math.max(1L, periodTicks)));
    }

    @Override
    public void runAsync(Runnable task) {
        Bukkit.getAsyncScheduler().runNow(plugin, t -> task.run());
    }

    @Override
    public void runAtLocation(Location location, Runnable task) {
        if (Bukkit.isOwnedByCurrentRegion(location)) {
            task.run();
        } else {
            Bukkit.getRegionScheduler().execute(plugin, location, task);
        }
    }

    @Override
    public void runOnEntity(Entity entity, Runnable task, Runnable retired) {
        if (Bukkit.isOwnedByCurrentRegion(entity)) {
            task.run();
            return;
        }
        ScheduledTask scheduled = entity.getScheduler().run(plugin, t -> task.run(), retired);
        // null means the entity is already retired: the retired callback is NOT invoked in that case.
        if (scheduled == null && retired != null) retired.run();
    }

    @Override
    public void runOnEntityLater(Entity entity, Runnable task, Runnable retired, long delayTicks) {
        ScheduledTask scheduled = entity.getScheduler().runDelayed(plugin, t -> task.run(), retired,
                Math.max(1L, delayTicks));
        if (scheduled == null && retired != null) retired.run();
    }

    @Override
    public CompletableFuture<Boolean> teleport(Entity entity, Location target) {
        // Synchronous Entity#teleport is not allowed on Folia.
        return entity.teleportAsync(target).exceptionally(t -> false);
    }

    @Override
    public boolean isOwned(Entity entity) {
        return Bukkit.isOwnedByCurrentRegion(entity);
    }

    @Override
    public void cancelAll() {
        Bukkit.getGlobalRegionScheduler().cancelTasks(plugin);
        Bukkit.getAsyncScheduler().cancelTasks(plugin);
    }
}
