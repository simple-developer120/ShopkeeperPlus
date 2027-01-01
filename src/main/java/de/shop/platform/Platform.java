package de.shop.platform;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.Locale;

/**
 * Runtime detection of the server software plus small helpers for APIs that exist on Paper only.
 *
 * <p>The plugin is compiled against the Paper API. Every call that Spigot does not offer is guarded here
 * by a feature check done on the <em>running</em> server, so the Paper-only bytecode is never executed
 * (and never resolved) on Spigot.</p>
 */
public final class Platform {

    /** Folia (region-threaded server). */
    public static final boolean FOLIA = classExists("io.papermc.paper.threadedregions.RegionizedServer");

    /** Paper's Adventure chat event exists (Paper, Purpur, Folia). Spigot only has AsyncPlayerChatEvent. */
    public static final boolean PAPER_CHAT_EVENT = classExists("io.papermc.paper.event.player.AsyncChatEvent");

    private static final boolean PLAYER_LOCALE = hasMethod(Player.class, "locale");

    private static final boolean SPAWN_WITH_REASON = hasMethod(World.class, "spawnEntity",
            Location.class, EntityType.class, CreatureSpawnEvent.SpawnReason.class);

    private static final boolean ZOMBIE_BURN_IN_DAY = hasMethod(Zombie.class, "setShouldBurnInDay", boolean.class);

    private Platform() {}

    public static String name() {
        if (FOLIA) return "Folia";
        if (PAPER_CHAT_EVENT) return "Paper-compatible";
        return "Spigot-compatible";
    }

    /** Client language of a player. Paper: {@code Player#locale()}; Spigot: {@code Player#getLocale()}. */
    @SuppressWarnings("deprecation")
    public static Locale localeOf(Player player) {
        if (PLAYER_LOCALE) return player.locale();
        String tag = player.getLocale();
        if (tag == null || tag.isBlank()) return null;
        return Locale.forLanguageTag(tag.replace('_', '-'));
    }

    /**
     * Spawns an entity with {@code SpawnReason.CUSTOM}. Paper has an explicit overload; on Spigot the
     * two-argument overload already uses CUSTOM.
     */
    public static Entity spawnEntity(World world, Location location, EntityType type) {
        if (SPAWN_WITH_REASON) {
            return world.spawnEntity(location, type, CreatureSpawnEvent.SpawnReason.CUSTOM);
        }
        return world.spawnEntity(location, type);
    }

    /**
     * Stops a zombie (e.g. a zombie villager shopkeeper) from burning in daylight. Only Paper has the API;
     * on Spigot the same effect is achieved by cancelling EntityCombustEvent for shopkeepers.
     */
    public static void preventDaylightBurning(Zombie zombie) {
        if (ZOMBIE_BURN_IN_DAY) zombie.setShouldBurnInDay(false);
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name, false, Platform.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean hasMethod(Class<?> type, String method, Class<?>... params) {
        try {
            type.getMethod(method, params);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
