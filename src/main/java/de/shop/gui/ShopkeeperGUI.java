package de.shop.gui;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.lang.Lang;
import de.shop.util.GuiItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ShopkeeperGUI {

    // ---- trade list ----
    public static final int SIZE = 27;
    public static final int TRADES_START = 0;
    public static final int TRADES_PER_PAGE = 18;
    public static final int SLOT_PREV = 21;
    public static final int SLOT_NEXT = 23;

    // ---- confirm screen (Back | glass | Item1 | glass | Item2 | glass | Buy) ----
    public static final int CONFIRM_SIZE = 9;
    public static final int CONFIRM_BACK = 0;
    public static final int CONFIRM_ITEM1 = 2;
    public static final int CONFIRM_ITEM2 = 4;
    public static final int CONFIRM_ARROW = 5;
    public static final int CONFIRM_BUY = 6;

    public enum BuyResult {
        /** Nothing happened (not enough items / invalid state). */
        FAILED,
        /** Bought, and the player can afford the same trade again: stay on the confirm screen. */
        SUCCESS_MORE,
        /** Bought, but the player cannot afford it again: go back to the trade list. */
        SUCCESS_DONE
    }

    private static final Map<UUID, UUID> viewingShopkeeper = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> viewingPage = new ConcurrentHashMap<>();
    /** Global recipe index of the trade shown on the confirm screen (-1 = none). */
    private static final Map<UUID, Integer> selectedTrade = new ConcurrentHashMap<>();
    /** The exact GUI inventory each player is currently looking at (identity-checked in listeners). */
    private static final Map<UUID, Inventory> viewingInventory = new ConcurrentHashMap<>();

    // ------------------------------------------------------------------ trade list

    public static void open(Player player, ShopData data, int page) {
        if (page < 0) page = 0;
        List<MerchantRecipe> recipes = data.getRecipes();
        int totalPages = Math.max(1, (int) Math.ceil((double) recipes.size() / TRADES_PER_PAGE));
        if (page >= totalPages) page = totalPages - 1;

        putShopkeeper(player, data);
        viewingPage.put(player.getUniqueId(), page);
        selectedTrade.put(player.getUniqueId(), -1);

        String displayName = shopName(player, data);

        ShopGuiHolder holder = new ShopGuiHolder(false);
        Inventory gui = Bukkit.createInventory(holder, SIZE,
                Lang.tr(player, "gui.shop.title", "name", displayName, "page", page + 1, "pages", totalPages));
        holder.setInventory(gui);

        ItemStack pane = staticItem(Material.GRAY_STAINED_GLASS_PANE, "§7");
        for (int i = 0; i < SIZE; i++) gui.setItem(i, pane.clone());

        if (page > 0) gui.setItem(SLOT_PREV, staticItem(Material.SPECTRAL_ARROW, Lang.tr(player, "gui.shop.previous")));
        if (page < totalPages - 1) gui.setItem(SLOT_NEXT, staticItem(Material.ARROW, Lang.tr(player, "gui.shop.next")));

        int start = page * TRADES_PER_PAGE;
        for (int i = 0; i < TRADES_PER_PAGE; i++) {
            int idx = start + i;
            if (idx >= recipes.size()) break;
            MerchantRecipe recipe = recipes.get(idx);
            if (recipe == null) continue;
            gui.setItem(TRADES_START + i, buildTradeDisplay(recipe, player));
        }

        viewingInventory.put(player.getUniqueId(), gui);
        player.openInventory(gui);
    }

    // ------------------------------------------------------------------ confirm screen

    /**
     * Opens the confirm screen for the recipe with the given global index, but only if the player
     * currently owns all required items. Otherwise the player gets feedback and stays on the list.
     */
    public static void openConfirm(Player player, ShopData data, int globalIndex) {
        List<MerchantRecipe> recipes = data.getRecipes();
        if (globalIndex < 0 || globalIndex >= recipes.size()) return;
        MerchantRecipe recipe = recipes.get(globalIndex);
        if (recipe == null) return;

        if (!canAfford(player, recipe.getIngredients())) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            Lang.send(player, "gui.shop.not-enough");
            return;
        }

        putShopkeeper(player, data);
        selectedTrade.put(player.getUniqueId(), globalIndex);

        ShopGuiHolder holder = new ShopGuiHolder(true);
        Inventory gui = Bukkit.createInventory(holder, CONFIRM_SIZE,
                Lang.tr(player, "gui.shop.confirm-title", "name", shopName(player, data)));
        holder.setInventory(gui);

        fillConfirm(player, gui, recipe);

        viewingInventory.put(player.getUniqueId(), gui);
        player.openInventory(gui);
    }

    private static void fillConfirm(Player player, Inventory gui, MerchantRecipe recipe) {
        ItemStack glass = staticItem(Material.BLACK_STAINED_GLASS_PANE, "§7");
        for (int i = 0; i < CONFIRM_SIZE; i++) gui.setItem(i, glass.clone());

        gui.setItem(CONFIRM_BACK, staticItem(Material.BARRIER, Lang.tr(player, "gui.shop.back")));

        List<ItemStack> ingredients = recipe.getIngredients();
        if (ingredients.size() > 0) gui.setItem(CONFIRM_ITEM1, ingredientDisplay(player, ingredients.get(0)));
        if (ingredients.size() > 1) gui.setItem(CONFIRM_ITEM2, ingredientDisplay(player, ingredients.get(1)));
  
        gui.setItem(CONFIRM_ARROW, staticItem(Material.ARROW, Lang.tr(player, "gui.shop.arrow")));

        gui.setItem(CONFIRM_BUY, resultDisplay(player, recipe, true));
    }

    public static BuyResult tryBuy(Player player, ShopData data) {
        Inventory gui = player.getOpenInventory().getTopInventory();
        if (!isConfirmGui(gui)) return BuyResult.FAILED;

        int idx = getSelectedTrade(player);
        List<MerchantRecipe> recipes = data.getRecipes();
        if (idx < 0 || idx >= recipes.size()) return BuyResult.FAILED;

        MerchantRecipe recipe = recipes.get(idx);
        if (recipe == null) return BuyResult.FAILED;
        List<ItemStack> ingredients = recipe.getIngredients();

        // Re-check at the moment of purchase: the inventory may have changed since the screen opened.
        if (!canAfford(player, ingredients)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            Lang.send(player, "gui.shop.not-enough");
            return BuyResult.FAILED;
        }

        for (ItemStack ing : ingredients) removeItems(player, ing, ing.getAmount());

        Map<Integer, ItemStack> leftover = player.getInventory().addItem(recipe.getResult().clone());
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }

        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1f, 1f);

        BuyResult result;
        if (canAfford(player, ingredients)) {
            fillConfirm(player, gui, recipe); // refresh "have" counts
            result = BuyResult.SUCCESS_MORE;
        } else {
            result = BuyResult.SUCCESS_DONE;
        }

        player.updateInventory();
        return result;
    }

    // ------------------------------------------------------------------ state

    /** ConcurrentHashMap does not accept null values. */
    private static void putShopkeeper(Player player, ShopData data) {
        UUID shopkeeper = data.getEntityUuid();
        if (shopkeeper != null) viewingShopkeeper.put(player.getUniqueId(), shopkeeper);
        else viewingShopkeeper.remove(player.getUniqueId());
    }

    public static UUID getViewingShopkeeper(Player player) { return viewingShopkeeper.get(player.getUniqueId()); }
    public static int getViewingPage(Player player) { return viewingPage.getOrDefault(player.getUniqueId(), 0); }
    public static int getSelectedTrade(Player player) { return selectedTrade.getOrDefault(player.getUniqueId(), -1); }

    public static void clearViewing(Player player) {
        viewingShopkeeper.remove(player.getUniqueId());
        viewingPage.remove(player.getUniqueId());
        selectedTrade.remove(player.getUniqueId());
        viewingInventory.remove(player.getUniqueId());
    }

    /** True for ANY shop GUI inventory (list or confirm), regardless of tracked player state. */
    public static boolean isShopGui(Inventory inv) {
        return inv != null && inv.getHolder() instanceof ShopGuiHolder;
    }

    /** True for the buy-confirmation screen. */
    public static boolean isConfirmGui(Inventory inv) {
        return inv != null && inv.getHolder() instanceof ShopGuiHolder h && h.isConfirm();
    }

    /** True only if {@code inv} is the very shop GUI instance this player currently has open. */
    public static boolean isShopInventory(Player player, Inventory inv) {
        if (inv == null) return false;
        Inventory tracked = viewingInventory.get(player.getUniqueId());
        return tracked != null && (tracked == inv || tracked.equals(inv));
    }

    /** Called when a player leaves: nothing is held in the GUI any more, just drop the state. */
    public static void releaseOnQuit(Player player) {
        clearViewing(player);
    }

    /** Closes every open shop GUI. Used on disable/reload. Each GUI is closed on its player's thread. */
    public static void closeAll() {
        VillagerShop plugin = VillagerShop.getInstance();
        for (UUID id : new ArrayList<>(viewingInventory.keySet())) {
            Player p = Bukkit.getPlayer(id);
            if (p == null) { viewingInventory.remove(id); continue; }
            plugin.scheduler().runOnEntity(p, () -> {
                clearViewing(p);
                p.closeInventory();
            }, null);
        }
    }

    // ------------------------------------------------------------------ item helpers

    private static String shopName(Player player, ShopData data) {
        return data.getCustomName() != null && !data.getCustomName().isEmpty()
                ? data.getCustomName()
                : Lang.tr(player, "gui.shop.default-name");
    }

    /** True if the player owns every ingredient (correctly handles two ingredients of the same type). */
    public static boolean canAfford(Player player, List<ItemStack> ingredients) {
        ItemStack[] contents = player.getInventory().getStorageContents();
        int[] left = new int[contents.length];
        for (int i = 0; i < contents.length; i++) {
            left[i] = contents[i] == null ? 0 : contents[i].getAmount();
        }

        for (ItemStack ing : ingredients) {
            int remaining = ing.getAmount();
            for (int i = 0; i < contents.length && remaining > 0; i++) {
                if (left[i] <= 0 || contents[i] == null || !contents[i].isSimilar(ing)) continue;
                int take = Math.min(left[i], remaining);
                left[i] -= take;
                remaining -= take;
            }
            if (remaining > 0) return false;
        }
        return true;
    }

    public static ItemStack buildTradeDisplay(MerchantRecipe recipe, Player player) {
        ItemStack display = recipe.getResult().clone();
        ItemMeta meta = display.getItemMeta();
        if (meta == null) return display;

        boolean canBuy = true;
        List<String> lore = new ArrayList<>();
        if (meta.hasLore()) lore.addAll(meta.getLore());
        lore.add("§7§m--------------------");
        lore.add(Lang.tr(player, "gui.shop.cost-header"));

        for (ItemStack ing : recipe.getIngredients()) {
            int have = countSimilar(player, ing);
            boolean ok = have >= ing.getAmount();
            if (!ok) canBuy = false;
            lore.add((ok ? "§a✔ " : "§c✘ ")
                    + Lang.tr(player, "gui.shop.cost-line", "amount", ing.getAmount(), "item", pretty(ing), "have", have));
        }

        lore.add("§7§m--------------------");
        lore.add(canBuy ? Lang.tr(player, "gui.shop.click-select") : Lang.tr(player, "gui.shop.not-enough"));
        meta.setLore(lore);
        display.setItemMeta(meta);
        return GuiItemUtil.mark(display);
    }

    private static ItemStack ingredientDisplay(Player player, ItemStack ing) {
        ItemStack display = ing.clone();
        ItemMeta meta = display.getItemMeta();
        if (meta != null) {
            int have = countSimilar(player, ing);
            boolean ok = have >= ing.getAmount();
            List<String> lore = new ArrayList<>();
            if (meta.hasLore()) lore.addAll(meta.getLore());
            lore.add("");
            lore.add((ok ? "§a✔ " : "§c✘ ")
                    + Lang.tr(player, "gui.shop.cost-line", "amount", ing.getAmount(), "item", pretty(ing), "have", have));
            meta.setLore(lore);
            display.setItemMeta(meta);
        }
        return GuiItemUtil.mark(display);
    }

    private static ItemStack resultDisplay(Player player, MerchantRecipe recipe, boolean canBuy) {
        ItemStack display = recipe.getResult().clone();
        ItemMeta meta = display.getItemMeta();
        if (meta != null) {
            List<String> lore = new ArrayList<>();
            if (meta.hasLore()) lore.addAll(meta.getLore());
            lore.add("");
            lore.add(canBuy ? "§a✔ " + Lang.tr(player, "gui.shop.click-buy")
                            : "§c✘ " + Lang.tr(player, "gui.shop.not-enough"));
            meta.setLore(lore);
            display.setItemMeta(meta);
        }
        return GuiItemUtil.mark(display);
    }

    private static ItemStack staticItem(Material mat, String name, String... lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) meta.setLore(Arrays.asList(lore));
            stack.setItemMeta(meta);
        }
        return GuiItemUtil.mark(stack);
    }

    private static String pretty(ItemStack item) {
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            return item.getItemMeta().getDisplayName();
        }
        String n = item.getType().name().toLowerCase().replace("_", " ");
        return n.substring(0, 1).toUpperCase() + n.substring(1);
    }

    public static int countSimilar(Player player, ItemStack needle) {
        int count = 0;
        for (ItemStack slot : player.getInventory().getStorageContents()) {
            if (slot == null) continue;
            if (slot.isSimilar(needle)) count += slot.getAmount();
        }
        return count;
    }

    private static void removeItems(Player player, ItemStack needle, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack slot = contents[i];
            if (slot == null || !slot.isSimilar(needle)) continue;
            int take = Math.min(slot.getAmount(), remaining);
            slot.setAmount(slot.getAmount() - take);
            remaining -= take;
            player.getInventory().setItem(i, slot.getAmount() <= 0 ? null : slot);
        }
        player.updateInventory();
    }
}
