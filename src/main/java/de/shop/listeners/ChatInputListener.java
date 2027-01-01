package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.lang.Lang;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Captures the next chat line of a player who is renaming a shopkeeper.
 *
 * <p>This class is the Spigot implementation (AsyncPlayerChatEvent). On Paper, Purpur and Folia the
 * {@link PaperChatInputListener} is registered instead and feeds the same {@link #handleInput} logic.
 * Chat events are asynchronous: nothing in here may touch Bukkit state directly, everything that does is
 * handed to the scheduler.</p>
 */
public class ChatInputListener implements Listener {

    private final VillagerShop plugin;

    /** Written by region threads, read by the async chat thread. */
    private static final Map<UUID, UUID> awaitingNameInput = new ConcurrentHashMap<>();

    public ChatInputListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    public static void awaitNameInput(Player player, UUID entityUuid) {
        awaitingNameInput.put(player.getUniqueId(), entityUuid);
    }

    public static void cancelAwait(Player player) {
        awaitingNameInput.remove(player.getUniqueId());
    }

    /** True if this player's next chat message should be captured. */
    public static boolean isAwaiting(Player player) {
        return awaitingNameInput.containsKey(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    @SuppressWarnings("deprecation")
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (!isAwaiting(player)) return;

        event.setCancelled(true);
        handleInput(plugin, player, event.getMessage());
    }

    /**
     * Processes the captured line. May be called from the async chat thread.
     */
    static void handleInput(VillagerShop plugin, Player player, String input) {
        UUID entityUuid = awaitingNameInput.remove(player.getUniqueId());
        if (entityUuid == null) return;

        // "cancel" always works, plus the localized cancel word of the player's language.
        if (input.equalsIgnoreCase("cancel") || input.equalsIgnoreCase(Lang.tr(player, "editor.cancel-word"))) {
            Lang.send(player, "editor.name-cancelled");
            return;
        }

        final String colored = ChatColor.translateAlternateColorCodes('&', input);

        // Leave the async chat thread. Entity lookup is done on the global thread (it is a thread-safe
        // UUID lookup); every read/write of the entity itself then happens on the entity's own thread.
        plugin.scheduler().runGlobal(() -> {
            Entity entity = Bukkit.getEntity(entityUuid);
            if (entity == null) {
                Lang.send(player, "general.shopkeeper-not-found");
                return;
            }

            plugin.scheduler().runOnEntity(entity, () -> applyName(plugin, player, entity, entityUuid, colored),
                    () -> Lang.send(player, "general.shopkeeper-not-found"));
        });
    }

    /** Runs on the thread that owns the entity. */
    private static void applyName(VillagerShop plugin, Player player, Entity entity, UUID entityUuid, String colored) {
        if (entity.isDead()) {
            Lang.send(player, "general.shopkeeper-not-found");
            return;
        }

        ShopData data = plugin.getShopDataManager().getByEntity(entityUuid);
        if (data == null) {
            Lang.send(player, "general.shopdata-not-found");
            return;
        }

        data.setCustomName(colored);

        if (entity instanceof Mob mob) {
            mob.setCustomName(colored);
            mob.setCustomNameVisible(false);
        }

        boolean renamed = plugin.getShopDataManager().renameFile(data, colored);

        plugin.getShopDataManager().save(data);

        if (renamed) {
            Lang.send(player, "command.renamed", "name", colored);
            Lang.send(player, "command.renamed-file", "file", data.getFileName());
        } else {
            Lang.send(player, "editor.name-file-failed");
        }
    }
}
