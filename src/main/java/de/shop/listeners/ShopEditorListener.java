package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.data.ShopDataManager;
import de.shop.gui.EditorGuiHolder;
import de.shop.gui.ShopkeeperGUI;
import de.shop.lang.Lang;
import de.shop.util.GuiItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class ShopEditorListener implements Listener {

    private final VillagerShop plugin;
    public static final String SHOPKEEPER_METADATA = "shopkeeperplus";
    public static final NamespacedKey SHOPKEEPER_KEY = new NamespacedKey("shopkeeperplus", "shopkeeper");
    public static final String PERM_EDITOR = "shopkeeperplus.editor";

    public ShopEditorListener(VillagerShop plugin) { this.plugin = plugin; }

    public static boolean isShopkeeper(Entity entity) {
        if (entity == null) return false;
        return entity.getPersistentDataContainer().has(SHOPKEEPER_KEY, PersistentDataType.BYTE)
                || entity.hasMetadata(SHOPKEEPER_METADATA);
    }

    public static void markAsShopkeeper(Entity entity, VillagerShop plugin) {
        entity.getPersistentDataContainer().set(SHOPKEEPER_KEY, PersistentDataType.BYTE, (byte) 1);
        entity.setMetadata(SHOPKEEPER_METADATA, new FixedMetadataValue(plugin, true));
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity clicked = event.getRightClicked();

        // ✅ این `if` مهم‌ترین تغییره! حالا هر موجود زنده‌ای (LivingEntity) رو قبول میکنه
        if (!(clicked instanceof LivingEntity)) return;
        if (!isShopkeeper(clicked)) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        event.setCancelled(true);

        ShopData data = plugin.getShopDataManager().getByEntity(clicked.getUniqueId());
        if (data == null) return;

        if (player.isSneaking()) {
            if (!player.hasPermission(PERM_EDITOR)) {
                Lang.send(player, "editor.no-permission");
                return;
            }
            openEditorGUI(player, clicked);
            return;
        }

        if (!data.isTradesOpen()) {
            Lang.send(player, "shop.closed");
            return;
        }

        // Spammed right-clicks (e.g. "fast use" cheats) must not re-open the GUI over and over.
        if (ShopkeeperGUI.isShopGui(player.getOpenInventory().getTopInventory())) return;

        ShopkeeperGUI.open(player, data, 0);
    }

    public void openEditorGUI(Player player, Entity entity) {
        plugin.getEditorGUIListener().setEditingEntity(player, entity);

        int currentPage = plugin.getPaginationManager().getPage(player);
        EditorGuiHolder holder = new EditorGuiHolder();
        Inventory gui = Bukkit.createInventory(holder, 45,
                Lang.tr(player, "gui.editor.title", "page", currentPage + 1));
        holder.setInventory(gui);

        ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
        List<MerchantRecipe> recipes = data != null ? data.getRecipes() : List.of();

        int pageStart = currentPage * EditorGUIListener.TRADES_PER_PAGE;
        for (int col = 0; col < EditorGUIListener.TRADES_PER_PAGE; col++) {
            int globalIndex = pageStart + col;
            if (globalIndex >= recipes.size()) break;

            MerchantRecipe recipe = recipes.get(globalIndex);
            if (recipe == null) continue;

            gui.setItem(EditorGUIListener.getResultSlot(col), recipe.getResult());

            List<ItemStack> ingredients = recipe.getIngredients();
            if (ingredients.size() == 1) {
                gui.setItem(EditorGUIListener.getCost1Slot(col), ingredients.get(0));
            } else if (ingredients.size() >= 2) {
                gui.setItem(EditorGUIListener.getCost1Slot(col), ingredients.get(0));
                gui.setItem(EditorGUIListener.getCost2Slot(col), ingredients.get(1));
            }
        }
        
        gui.setItem(EditorGUIListener.SLOT_ARMOR, item(Material.ARMOR_STAND, Lang.tr(player, "gui.editor.equipment.name"), Lang.tr(player, "gui.editor.equipment.lore")));

        boolean isOpen = data != null && data.isTradesOpen();
        Material bannerMat = isOpen ? Material.GREEN_BANNER : Material.RED_BANNER;
        String bannerName = Lang.tr(player, isOpen ? "gui.editor.trades-open" : "gui.editor.trades-closed");
        
        gui.setItem(EditorGUIListener.SLOT_CLOSE_TRADE, item(bannerMat, bannerName, Lang.tr(player, "gui.editor.trades-toggle")));
        gui.setItem(EditorGUIListener.SLOT_TELEPORT, item(Material.ENDER_PEARL, Lang.tr(player, "gui.editor.teleport")));
        gui.setItem(EditorGUIListener.SLOT_DELETE, item(Material.BONE, Lang.tr(player, "gui.editor.delete")));

        String currentName = (data != null && data.getCustomName() != null) ? data.getCustomName() : ShopDataManager.DEFAULT_NAME;
        gui.setItem(EditorGUIListener.SLOT_NAME_TAG, item(Material.NAME_TAG, Lang.tr(player, "gui.editor.rename.name"),
                Lang.tr(player, "gui.editor.rename.current", "name", currentName),
                Lang.tr(player, "gui.editor.rename.click")));

        // ✅ نمایش دکمه رنگ بج فقط برای Villager
        if (entity instanceof Villager) {
            int badgeLevel = (data != null) ? data.getVillagerLevel() : 1;
            gui.setItem(EditorGUIListener.SLOT_BADGE, getBadgeColorItem(player, badgeLevel));
            
            Villager v = (Villager) entity;
            gui.setItem(EditorGUIListener.SLOT_PROFESSION, getProfessionItem(player, v.getProfession()));
            gui.setItem(EditorGUIListener.SLOT_TYPE, getTypeItem(player, v.getVillagerType()));
        } 
        else if (entity instanceof ZombieVillager) {
            ZombieVillager zv = (ZombieVillager) entity;
            gui.setItem(EditorGUIListener.SLOT_PROFESSION, getProfessionItem(player, zv.getVillagerProfession()));
        }

        // ✅ نمایش دکمه بچه فقط برای موجوداتی که Ageable هستند (مثل Creeper, Cow, Pig و...)
        if (entity instanceof Ageable) {
            Ageable ageable = (Ageable) entity;
            gui.setItem(EditorGUIListener.SLOT_BABY, item(Material.EGG, Lang.tr(player, "gui.editor.baby.name"),
                Lang.tr(player, "gui.editor.baby.current", "state",
                        Lang.tr(player, ageable.isAdult() ? "gui.editor.baby.adult" : "gui.editor.baby.baby"))));
        }

        if (currentPage < EditorGUIListener.MAX_PAGES - 1) gui.setItem(EditorGUIListener.SLOT_NEXT_PAGE, item(Material.ARROW, Lang.tr(player, "gui.editor.next-page")));
        if (currentPage > 0) gui.setItem(EditorGUIListener.SLOT_PREV_PAGE, item(Material.SPECTRAL_ARROW, Lang.tr(player, "gui.editor.prev-page")));

        player.openInventory(gui);
    }

    private ItemStack getBadgeColorItem(Player player, int level) {
        Material mat;
        int shown;
        switch (level) {
            case 2: mat = Material.IRON_INGOT; shown = 2; break;
            case 3: mat = Material.GOLD_INGOT; shown = 3; break;
            case 4: mat = Material.EMERALD; shown = 4; break;
            case 5: mat = Material.DIAMOND; shown = 5; break;
            default: mat = Material.COBBLESTONE; shown = 1; break;
        }
        String name = Lang.tr(player, "gui.editor.badge.level-" + shown);

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Lang.tr(player, "gui.editor.badge.name"));
            meta.setLore(Collections.singletonList(
                    Lang.tr(player, "gui.editor.badge.current", "badge", name, "level", level)));
            item.setItemMeta(meta);
        }
        return GuiItemUtil.mark(item);
    }

    private ItemStack getProfessionItem(Player player, Villager.Profession prof) {
        Material mat = Material.BARRIER;
        Color color = null;
        switch (prof) {
            case NONE: mat = Material.BARRIER; break;
            case FISHERMAN: mat = Material.FISHING_ROD; break;
            case LEATHERWORKER: mat = Material.LEATHER; break;
            case MASON: mat = Material.STONECUTTER; break;
            case FLETCHER: mat = Material.FLETCHING_TABLE; break;
            case WEAPONSMITH: mat = Material.GRINDSTONE; break;
            case TOOLSMITH: mat = Material.SMITHING_TABLE; break;
            case LIBRARIAN: mat = Material.LECTERN; break;
            case SHEPHERD: mat = Material.LOOM; break;
            case FARMER: mat = Material.WHEAT; break;
            case CLERIC: mat = Material.BREWING_STAND; break;
            case NITWIT: mat = Material.LEATHER_CHESTPLATE; color = Color.fromRGB(0x008000); break;
            case CARTOGRAPHER: mat = Material.CARTOGRAPHY_TABLE; break;
            case ARMORER: mat = Material.BLAST_FURNACE; break;
            case BUTCHER: mat = Material.SMOKER; break;
        }
        
        ItemStack item = new ItemStack(mat);
        if (mat == Material.LEATHER_CHESTPLATE && color != null) {
            LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
            if (meta != null) { meta.setColor(color); item.setItemMeta(meta); }
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Lang.tr(player, "gui.editor.profession.name"));
            meta.setLore(Collections.singletonList(Lang.tr(player, "gui.editor.profession.current", "value", prof.name())));
            item.setItemMeta(meta);
        }
        return GuiItemUtil.mark(item);
    }

    private ItemStack getTypeItem(Player player, Villager.Type type) {
        Color color;
        switch (type) {
            case PLAINS: color = Color.fromRGB(0xA06540); break;
            case JUNGLE: color = Color.fromRGB(0xFFD200); break;
            case TAIGA: color = Color.fromRGB(0xC1A998); break;
            case DESERT: color = Color.fromRGB(0xFFA500); break;
            case SAVANNA: color = Color.fromRGB(0xFF0000); break;
            case SWAMP: color = Color.fromRGB(0x8932B8); break;
            case SNOW: color = Color.fromRGB(0x169C9C); break;
            default: color = Color.fromRGB(0xA06540); break;
        }

        ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        if (meta != null) {
            meta.setColor(color);
            meta.setDisplayName(Lang.tr(player, "gui.editor.type.name"));
            meta.setLore(Collections.singletonList(Lang.tr(player, "gui.editor.type.current", "value", type.name())));
            item.setItemMeta(meta);
        }
        return GuiItemUtil.mark(item);
    }

    private ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;
        meta.setDisplayName(name);
        if (lore.length > 0) meta.setLore(Arrays.asList(lore));
        stack.setItemMeta(meta);
        return GuiItemUtil.mark(stack);
    }
}