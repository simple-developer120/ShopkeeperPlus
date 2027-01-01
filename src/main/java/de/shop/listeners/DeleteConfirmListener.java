package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.gui.DeleteConfirmHolder;
import de.shop.lang.Lang;
import de.shop.util.GuiItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Delete this shopkeeper?" confirmation, opened by the bone in the editor.
 *
 * <p>Items of incomplete trade columns that were in the editor are held here while the question is open:
 * they go back to the player if the deletion is cancelled (or the GUI is simply closed), and they are
 * NOT returned when the shopkeeper is actually deleted.</p>
 */
public class DeleteConfirmListener implements Listener {

    public static final int SLOT_CONFIRM = 2;
    public static final int SLOT_INFO = 4;
    public static final int SLOT_CANCEL = 6;

    private record Pending(UUID entityUuid, List<ItemStack> held) {}

    /** Player -> what they are being asked about. Player inventory events run on different threads on Folia. */
    private static final Map<UUID, Pending> pending = new ConcurrentHashMap<>();

    private final VillagerShop plugin;

    public DeleteConfirmListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    /** Opens the confirmation. Must be called on the player's thread. */
    public static void open(VillagerShop plugin, Player player, Entity entity, List<ItemStack> held) {
        ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
        String name = data != null && data.getCustomName() != null && !data.getCustomName().isEmpty()
                ? data.getCustomName() : Lang.tr(player, "gui.shop.default-name");
        int trades = data != null ? data.getRecipes().size() : 0;

        DeleteConfirmHolder holder = new DeleteConfirmHolder();
        Inventory gui = Bukkit.createInventory(holder, 9, Lang.tr(player, "gui.delete.title"));
        holder.setInventory(gui);

        ItemStack glass = button(Material.GRAY_STAINED_GLASS_PANE, "§7");
        for (int i = 0; i < 9; i++) gui.setItem(i, glass.clone());
        gui.setItem(SLOT_CONFIRM, button(Material.LIME_CONCRETE,
                Lang.tr(player, "gui.delete.confirm.name"), Lang.tr(player, "gui.delete.confirm.lore")));
        gui.setItem(SLOT_INFO, button(Material.BONE,
                Lang.tr(player, "gui.delete.info.name"),
                Lang.tr(player, "gui.delete.info.shop", "name", name),
                Lang.tr(player, "gui.delete.info.trades", "count", trades)));
        gui.setItem(SLOT_CANCEL, button(Material.RED_CONCRETE,
                Lang.tr(player, "gui.delete.cancel.name"), Lang.tr(player, "gui.delete.cancel.lore")));

        pending.put(player.getUniqueId(), new Pending(entity.getUniqueId(), new ArrayList<>(held)));
        player.openInventory(gui);
    }

    private static ItemStack button(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) meta.setLore(java.util.Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        return GuiItemUtil.mark(item);
    }

    // ------------------------------------------------------------------ events

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        Inventory top = event.getView().getTopInventory();
        if (!DeleteConfirmHolder.is(top)) return;

        // Nothing can be taken, moved or placed while this GUI is open.
        event.setCancelled(true);

        Inventory clicked = event.getClickedInventory();
        if (clicked == null || !clicked.equals(top)) return;

        int slot = event.getRawSlot();
        if (slot == SLOT_CONFIRM) confirm(player);
        else if (slot == SLOT_CANCEL) cancel(player);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent event) {
        if (DeleteConfirmHolder.is(event.getView().getTopInventory())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onCreative(InventoryCreativeEvent event) {
        if (DeleteConfirmHolder.is(event.getView().getTopInventory())) event.setCancelled(true);
    }

    /** Closing the question without answering counts as "cancel": the held items go back, the shop stays. */
    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!DeleteConfirmHolder.is(event.getView().getTopInventory())) return;

        Pending p = pending.remove(player.getUniqueId());
        if (p == null) return; // already answered
        plugin.getEditorGUIListener().giveBack(player, p.held());
        plugin.getEditorGUIListener().clearEditingEntity(player);
    }

    // ------------------------------------------------------------------ answers

    private void confirm(Player player) {
        Pending p = pending.remove(player.getUniqueId());
        if (p == null) return;

        // The shopkeeper and its trades are deleted; the held items are deliberately NOT handed back.
        ShopData data = plugin.getShopDataManager().getByEntity(p.entityUuid());
        if (data != null) plugin.getShopDataManager().delete(data);

        Entity entity = Bukkit.getEntity(p.entityUuid());
        if (entity != null) plugin.scheduler().runOnEntity(entity, entity::remove, null);

        plugin.getEditorGUIListener().clearEditingEntity(player);
        player.closeInventory();
        Lang.send(player, "editor.deleted");
    }

    private void cancel(Player player) {
        Pending p = pending.remove(player.getUniqueId());
        if (p == null) return;

        plugin.getEditorGUIListener().giveBack(player, p.held());

        Entity entity = Bukkit.getEntity(p.entityUuid());
        if (entity == null) {
            plugin.getEditorGUIListener().clearEditingEntity(player);
            player.closeInventory();
            Lang.send(player, "general.shopkeeper-not-found");
            return;
        }
        plugin.getShopEditorListener().openEditorGUI(player, entity);
    }
}
