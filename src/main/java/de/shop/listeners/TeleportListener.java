package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.lang.Lang;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.RayTraceResult;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TeleportListener implements Listener {

    private final VillagerShop plugin;
    /** Interact events of different players run on different region threads on Folia. */
    private final Map<UUID, UUID> awaitingTeleport = new ConcurrentHashMap<>();

    public TeleportListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    public void startTeleportMode(Player player, UUID shopkeeperUuid) {
        awaitingTeleport.put(player.getUniqueId(), shopkeeperUuid);
        Lang.send(player, "teleport.start");
        Lang.send(player, "teleport.start-cancel");
    }

    public void cancelTeleportMode(Player player) {
        awaitingTeleport.remove(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!awaitingTeleport.containsKey(player.getUniqueId())) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Action action = event.getAction();

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);

            UUID shopkeeperUuid = awaitingTeleport.get(player.getUniqueId());
            Entity found = Bukkit.getEntity(shopkeeperUuid);
            if (found == null) {
                Lang.send(player, "general.shopkeeper-not-found");
                cancelTeleportMode(player);
                return;
            }

            // Ray tracing belongs to the player's thread (this event runs on it).
            Location target = getLookedAtLocation(player, 10);
            if (target == null) {
                Lang.send(player, "teleport.no-target");
                return;
            }

            // The shopkeeper may be owned by another region than the player: move it on ITS thread,
            // with the platform's teleport (asynchronous on Folia).
            cancelTeleportMode(player);
            final Location destination = target;
            plugin.scheduler().runOnEntity(found, () -> {
                if (found.isDead()) {
                    Lang.send(player, "general.shopkeeper-not-found");
                    return;
                }

                plugin.scheduler().teleport(found, destination).thenAccept(ok -> {
                    ShopData data = plugin.getShopDataManager().getByEntity(shopkeeperUuid);
                    if (data != null) {
                        data.setLocation(destination);
                        plugin.getShopDataManager().save(data);
                    }
                    Lang.send(player, "teleport.done");
                });
            }, () -> Lang.send(player, "general.shopkeeper-not-found"));
            return;
        }

        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            event.setCancelled(true);
            cancelTeleportMode(player);
            Lang.send(player, "teleport.cancelled");
        }
    }

    private Location getLookedAtLocation(Player player, int maxDistance) {
        RayTraceResult result = player.rayTraceBlocks(maxDistance);
        if (result != null && result.getHitBlock() != null) {
            Block block = result.getHitBlock();
            return block.getLocation().add(0.5, 1, 0.5);
        }
        return null;
    }
}
