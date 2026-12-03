package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.data.ShopDataManager;
import de.shop.lang.Lang;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatInputListener implements Listener {

    private final VillagerShop plugin;

    private static final Map<UUID, UUID> awaitingNameInput = new HashMap<>();

    public ChatInputListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    public static void awaitNameInput(Player player, UUID entityUuid) {
        awaitingNameInput.put(player.getUniqueId(), entityUuid);
    }

    public static void cancelAwait(Player player) {
        awaitingNameInput.remove(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        UUID entityUuid = awaitingNameInput.get(player.getUniqueId());
        if (entityUuid == null) return;

        event.setCancelled(true);
        awaitingNameInput.remove(player.getUniqueId());

        String input = PlainTextComponentSerializer.plainText().serialize(event.message());

        // "cancel" always works, plus the localized cancel word of the player's language.
        if (input.equalsIgnoreCase("cancel") || input.equalsIgnoreCase(Lang.tr(player, "editor.cancel-word"))) {
            Lang.send(player, "editor.name-cancelled");
            return;
        }

        final String colored = ChatColor.translateAlternateColorCodes('&', input);

        Bukkit.getScheduler().runTask(plugin, () -> {
            Entity entity = Bukkit.getEntity(entityUuid);
            if (entity == null || entity.isDead()) {
                Lang.send(player, "general.shopkeeper-not-found");
                return;
            }

            ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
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
        });
    }
}
