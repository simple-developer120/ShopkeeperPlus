package de.shop.platform;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.concurrent.CompletableFuture;

/**
 * Thread-ownership aware scheduling.
 *
 * <p>On Bukkit-style servers (Spigot, Paper, Purpur) everything runs on the single main thread and the
 * implementation is a thin wrapper around the BukkitScheduler. On Folia every world, entity and chunk belongs
 * to a region thread, so every operation states <em>which</em> thread it needs:</p>
 *
 * <ul>
 *   <li>{@link #runGlobal} / {@link #runGlobalLater} / {@link #runGlobalTimer}: plugin-wide work that touches
 *       no world or entity state (data bookkeeping, dispatching other tasks).</li>
 *   <li>{@link #runAtLocation}: world / block / chunk work and spawning entities at a location.</li>
 *   <li>{@link #runOnEntity}: anything that reads or writes the state of one entity (incl. players).</li>
 *   <li>{@link #runAsync}: blocking I/O. Never touch Bukkit state there.</li>
 * </ul>
 */
public interface SchedulerAdapter {

    boolean isFolia();

    TaskHandle runGlobal(Runnable task);

    TaskHandle runGlobalLater(Runnable task, long delayTicks);

    TaskHandle runGlobalTimer(Runnable task, long delayTicks, long periodTicks);

    void runAsync(Runnable task);

    /**
     * Runs {@code task} on the thread that owns {@code location}. Runs inline when the current thread
     * already owns it, otherwise it is scheduled.
     */
    void runAtLocation(Location location, Runnable task);

    /**
     * Runs {@code task} on the thread that owns {@code entity}. Runs inline when the current thread
     * already owns it, otherwise it is scheduled. {@code retired} (may be {@code null}) runs instead of
     * {@code task} if the entity was removed before the task could run.
     */
    void runOnEntity(Entity entity, Runnable task, Runnable retired);

    /** Like {@link #runOnEntity} but always deferred by {@code delayTicks} (minimum one tick). */
    void runOnEntityLater(Entity entity, Runnable task, Runnable retired, long delayTicks);

    /** Teleports an entity the way the platform requires (async on Folia). */
    CompletableFuture<Boolean> teleport(Entity entity, Location target);

    /** True if the current thread may safely access this entity's state. */
    boolean isOwned(Entity entity);

    /** Cancels all plugin tasks that can be cancelled in bulk. */
    void cancelAll();
}
