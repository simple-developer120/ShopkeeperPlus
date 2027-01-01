package de.shop.gui;

import de.shop.VillagerShop;
import de.shop.lang.Lang;
import de.shop.util.GuiItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class EquipmentGUI {
    public static final int SIZE = 9;
    public static final int SLOT_HELMET = 0;
    public static final int SLOT_CHEST = 1;
    public static final int SLOT_LEGS = 2;
    public static final int SLOT_BOOTS = 3;
    public static final int SLOT_MAIN_HAND = 4;
    public static final int SLOT_OFF_HAND = 5;
    public static final int SLOT_CLOSE = 8;

    /**
     * Opens the equipment editor. The entity's equipment is read on the thread that owns the entity,
     * the inventory is built and opened on the player's own thread (they can differ on Folia).
     */
    public static void open(Player player, Entity entity) {
        VillagerShop plugin = VillagerShop.getInstance();
        plugin.scheduler().runOnEntity(entity, () -> {
            ItemStack[] snapshot = new ItemStack[6];
            if (entity instanceof org.bukkit.entity.LivingEntity living) {
                org.bukkit.inventory.EntityEquipment eq = living.getEquipment();
                if (eq != null) {
                    snapshot[SLOT_HELMET] = eq.getHelmet();
                    snapshot[SLOT_CHEST] = eq.getChestplate();
                    snapshot[SLOT_LEGS] = eq.getLeggings();
                    snapshot[SLOT_BOOTS] = eq.getBoots();
                    snapshot[SLOT_MAIN_HAND] = eq.getItemInMainHand();
                    snapshot[SLOT_OFF_HAND] = eq.getItemInOffHand();
                }
            }
            plugin.scheduler().runOnEntity(player, () -> openWith(player, snapshot), null);
        }, () -> plugin.scheduler().runOnEntity(player,
                () -> Lang.send(player, "general.shopkeeper-not-found"), null));
    }

    private static void openWith(Player player, ItemStack[] snapshot) {
        EquipmentGuiHolder holder = new EquipmentGuiHolder();
        Inventory gui = Bukkit.createInventory(holder, SIZE, Lang.tr(player, "gui.equipment.title"));
        holder.setInventory(gui);

        for (int i = 0; i < 6; i++) gui.setItem(i, null);

        gui.setItem(6, staticItem(Material.GRAY_STAINED_GLASS_PANE, "§7"));
        gui.setItem(7, staticItem(Material.GRAY_STAINED_GLASS_PANE, "§7"));
        gui.setItem(SLOT_CLOSE, staticItem(Material.BARRIER, Lang.tr(player, "gui.close")));

        for (int i = 0; i < snapshot.length; i++) {
            if (snapshot[i] != null) gui.setItem(i, snapshot[i]);
        }

        player.openInventory(gui);
    }

    private static ItemStack staticItem(Material mat, String name) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            stack.setItemMeta(meta);
        }
        return GuiItemUtil.mark(stack);
    }
  }
