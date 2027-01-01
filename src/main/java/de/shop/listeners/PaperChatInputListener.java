package de.shop.listeners;

import de.shop.VillagerShop;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Chat input capture for Paper, Purpur and Folia (Adventure based {@link AsyncChatEvent}).
 * Never loaded on Spigot: it is only registered when {@code Platform.PAPER_CHAT_EVENT} is true.
 */
public class PaperChatInputListener implements Listener {

    private final VillagerShop plugin;

    public PaperChatInputListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!ChatInputListener.isAwaiting(player)) return;

        event.setCancelled(true);
        String input = PlainTextComponentSerializer.plainText().serialize(event.message());
        ChatInputListener.handleInput(plugin, player, input);
    }
}
