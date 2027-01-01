package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.gui.ShopkeeperGUI;
import de.shop.util.GuiItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;

import java.util.UUID;

public class ShopkeeperGUIListener implements Listener {

    private final VillagerShop plugin;

    public ShopkeeperGUIListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Inventory top = event.getView().getTopInventory();
        if (!ShopkeeperGUI.isShopGui(top)) return;

        ClickType click = event.getClick();
        InventoryAction action = event.getAction();

        // Creative middle-click ("clone stack") would copy display items to the cursor.
        if (click == ClickType.CREATIVE || action == InventoryAction.CLONE_STACK) {
            event.setCancelled(true);
            GuiItemUtil.resync(plugin, player, true);
            return;
        }

        // Double-click gathers matching items from BOTH inventories into the cursor.
        if (click == ClickType.DOUBLE_CLICK || action == InventoryAction.COLLECT_TO_CURSOR) {
            event.setCancelled(true);
            GuiItemUtil.resync(plugin, player, false);
            return;
        }

        Inventory clicked = event.getClickedInventory();
        if (clicked == null) return;

        // Clicks in the player's own inventory: allowed, except shift-click into the GUI.
        if (!clicked.equals(top)) {
            if (event.isShiftClick() || action == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.setCancelled(true);
            }
            return;
        }

        // From here on: click inside the shop GUI itself. Nothing may be taken or placed.
        event.setCancelled(true);
        if (!ShopkeeperGUI.isShopInventory(player, top)) return; // stale / replaced GUI

        UUID skUuid = ShopkeeperGUI.getViewingShopkeeper(player);
        ShopData data = skUuid == null ? null : plugin.getShopDataManager().getByEntity(skUuid);
        if (data == null) { player.closeInventory(); return; }

        int slot = event.getRawSlot();
        if (ShopkeeperGUI.isConfirmGui(top)) {
            handleConfirmClick(player, data, top, slot);
        } else {
            handleListClick(player, data, top, slot);
        }
    }

    private void handleListClick(Player player, ShopData data, Inventory top, int slot) {
        int page = ShopkeeperGUI.getViewingPage(player);

        if (slot == ShopkeeperGUI.SLOT_PREV) {
            later(player, top, () -> ShopkeeperGUI.open(player, data, Math.max(0, page - 1)));
            return;
        }

        if (slot == ShopkeeperGUI.SLOT_NEXT) {
            later(player, top, () -> ShopkeeperGUI.open(player, data, page + 1));
            return;
        }

        if (slot >= ShopkeeperGUI.TRADES_START
                && slot < ShopkeeperGUI.TRADES_START + ShopkeeperGUI.TRADES_PER_PAGE) {
            int globalIndex = page * ShopkeeperGUI.TRADES_PER_PAGE + (slot - ShopkeeperGUI.TRADES_START);
            // Only opens the confirm screen if the player owns all required items.
            later(player, top, () -> ShopkeeperGUI.openConfirm(player, data, globalIndex));
        }
    }

    private void handleConfirmClick(Player player, ShopData data, Inventory top, int slot) {
        if (slot == ShopkeeperGUI.CONFIRM_BACK) {
            later(player, top, () -> ShopkeeperGUI.open(player, data, ShopkeeperGUI.getViewingPage(player)));
            return;
        }

        if (slot == ShopkeeperGUI.CONFIRM_BUY) {
            ShopkeeperGUI.BuyResult result = ShopkeeperGUI.tryBuy(player, data);
            if (result == ShopkeeperGUI.BuyResult.SUCCESS_DONE) {
                // Can't afford another one: return to the trade list.
                later(player, top, () -> ShopkeeperGUI.open(player, data, ShopkeeperGUI.getViewingPage(player)));
            }
        }
    }

    /**
     * Runs {@code action} next tick (never swap inventories inside a click event), but only if the
     * player still has that same GUI open: spam-clicking or closing in between must not re-trigger it.
     */
    private void later(Player player, Inventory fromGui, Runnable action) {
        // Player-bound work: runs on the player's own thread (region thread on Folia).
        plugin.scheduler().runOnEntityLater(player, () -> {
            if (!player.isOnline()) return;
            if (!ShopkeeperGUI.isShopInventory(player, fromGui)) return;
            action.run();
        }, null, 1L);
    }

    /** Dragging the cursor over GUI slots would place/replace items inside the shop GUI. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        Inventory top = event.getView().getTopInventory();
        if (!ShopkeeperGUI.isShopGui(top)) return;

        int size = top.getSize();
        for (int raw : event.getRawSlots()) {
            if (raw < size) {
                event.setCancelled(true);
                GuiItemUtil.resync(plugin, player, false);
                return;
            }
        }
    }

    /** Creative-mode slot packets are a separate event type and bypass InventoryClickEvent handlers. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onCreative(InventoryCreativeEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        Inventory top = event.getView().getTopInventory();
        if (ShopkeeperGUI.isShopGui(top) || GuiItemUtil.isGuiItem(event.getCursor())) {
            event.setCancelled(true);
            GuiItemUtil.resync(plugin, player, true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        Inventory inv = event.getInventory();
        if (!ShopkeeperGUI.isShopGui(inv)) return;

        // Only drop player state if this was the GUI currently tracked for them
        // (a replaced GUI, e.g. list -> confirm, must not wipe the new one's state).
        if (ShopkeeperGUI.isShopInventory(player, inv)) ShopkeeperGUI.clearViewing(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        ShopkeeperGUI.releaseOnQuit(event.getPlayer());
    }
}
