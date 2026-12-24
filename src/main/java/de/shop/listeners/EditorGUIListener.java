package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.gui.EditorGuiHolder;
import de.shop.gui.EquipmentGUI;
import de.shop.lang.Lang;
import org.bukkit.Bukkit;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.entity.ZombieVillager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;

import java.util.*;

public class EditorGUIListener implements Listener {

    private final VillagerShop plugin;

    public static final int TRADES_PER_PAGE = 9;
    public static final int MAX_PAGES = 20;
    public static final int EDITABLE_MAX_SLOT = 26;

    // Editor layout (one trade per column):
    //   row 1 (slots 0-8)   = received item
    //   row 2 (slots 9-17)  = second required item (optional)
    //   row 3 (slots 18-26) = first required item
    public static int getResultSlot(int col) { return col; }
    public static int getCost1Slot(int col)  { return 18 + col; }
    public static int getCost2Slot(int col)  { return 9 + col; }
        
    public static final int SLOT_CLOSE_TRADE = 36;
    public static final int SLOT_PREV_PAGE   = 27;
    public static final int SLOT_TELEPORT    = 38;
    public static final int SLOT_BABY        = 40;
    public static final int SLOT_TYPE        = 42;
    public static final int SLOT_PROFESSION  = 41;
    public static final int SLOT_DELETE      = 44;
    public static final int SLOT_NEXT_PAGE   = 35;
    public static final int SLOT_NAME_TAG    = 37;
    public static final int SLOT_ARMOR       = 39;
    public static final int SLOT_BADGE       = 43;

    private static final Villager.Profession[] CUSTOM_PROFESSIONS = {
            Villager.Profession.NONE, Villager.Profession.FISHERMAN, Villager.Profession.LEATHERWORKER,
            Villager.Profession.MASON, Villager.Profession.FLETCHER, Villager.Profession.WEAPONSMITH,
            Villager.Profession.TOOLSMITH, Villager.Profession.LIBRARIAN, Villager.Profession.SHEPHERD,
            Villager.Profession.FARMER, Villager.Profession.CLERIC, Villager.Profession.NITWIT,
            Villager.Profession.CARTOGRAPHER, Villager.Profession.ARMORER, Villager.Profession.BUTCHER
    };

    private static final Villager.Type[] CUSTOM_TYPES = {
            Villager.Type.PLAINS, Villager.Type.JUNGLE, Villager.Type.TAIGA, 
            Villager.Type.DESERT, Villager.Type.SAVANNA, Villager.Type.SWAMP, 
            Villager.Type.SNOW
    };

    private final Map<UUID, UUID> editingEntity = new HashMap<>();
    private final Set<UUID> skipNextClose = new HashSet<>();

    public EditorGUIListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    public void setEditingEntity(Player player, Entity entity) {
        editingEntity.put(player.getUniqueId(), entity.getUniqueId());
    }

    public void clearEditingEntity(Player player) {
        editingEntity.remove(player.getUniqueId());
    }

    private Entity getEditingEntity(Player player) {
        UUID uuid = editingEntity.get(player.getUniqueId());
        if (uuid == null) return null;
        Entity e = Bukkit.getEntity(uuid);
        if (e != null && !e.isDead()) return e;
        return null;
    }

    public void markSkipNextClose(Player player) {
        skipNextClose.add(player.getUniqueId());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (!EditorGuiHolder.is(event.getView().getTopInventory())) return;

        int slot = event.getSlot();
        Inventory clickedInv = event.getClickedInventory();
        Inventory topInv = event.getView().getTopInventory();
        Inventory bottomInv = event.getView().getBottomInventory();

        if (clickedInv != null && clickedInv.equals(bottomInv)) {
            if (event.isShiftClick() && event.getRawSlot() > EDITABLE_MAX_SLOT) {
                event.setCancelled(true);
            }
            return;
        }

        if (clickedInv != null && clickedInv.equals(topInv)) {
            if (slot <= EDITABLE_MAX_SLOT) return;

            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType().isAir()) return;

            Entity entity = getEditingEntity(player);
            if (entity == null) {
                player.closeInventory();
                Lang.send(player, "general.shopkeeper-not-found");
                return;
            }

            if (slot == SLOT_ARMOR) {
                if (entity instanceof org.bukkit.entity.LivingEntity) {
                    markSkipNextClose(player);
                    player.closeInventory();
                    plugin.getEquipmentGUIListener().setEditingEntity(player, entity);
                    EquipmentGUI.open(player, entity);
                }
            }
            else if (slot == SLOT_NAME_TAG) {
                saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                markSkipNextClose(player);
                player.closeInventory();
                ChatInputListener.awaitNameInput(player, entity.getUniqueId());
                Lang.send(player, "editor.rename-prompt");
                Lang.send(player, "editor.rename-hint", "cancel", Lang.tr(player, "editor.cancel-word"));
            }
            else if (slot == SLOT_CLOSE_TRADE) {
                ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                if (data != null) {
                    boolean newState = !data.isTradesOpen();
                    data.setTradesOpen(newState);
                    plugin.getShopDataManager().save(data);
                    Lang.send(player, newState ? "editor.trades-opened" : "editor.trades-closed");
                    saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                    markSkipNextClose(player);
                    plugin.getShopEditorListener().openEditorGUI(player, entity);
                }
            }
            else if (slot == SLOT_BADGE) {
                if (entity instanceof Villager v) {
                    ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                    if (sData != null) {
                        int nextLevel = sData.getVillagerLevel() + 1;
                        if (nextLevel > 5) nextLevel = 1;
                        
                        sData.setVillagerLevel(nextLevel);
                        v.setVillagerLevel(nextLevel);
                        if (v.getVillagerExperience() == 0) v.setVillagerExperience(1);
                        
                        plugin.getShopDataManager().save(sData);
                        saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                        markSkipNextClose(player);
                        plugin.getShopEditorListener().openEditorGUI(player, entity);
                    }
                }
            }
            else if (slot == SLOT_PROFESSION) {
                if (entity instanceof Villager v) {
                    int current = Arrays.asList(CUSTOM_PROFESSIONS).indexOf(v.getProfession());
                    if (current == -1) current = 0;
                    int next = (current + 1) % CUSTOM_PROFESSIONS.length;
                    Villager.Profession nextProf = CUSTOM_PROFESSIONS[next];
                    
                    v.setProfession(nextProf);
                    
                    ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                    if (sData != null) {
                        sData.setProfession(nextProf.name());
                        plugin.getShopDataManager().save(sData);
                    }
                    
                    Lang.send(player, "editor.profession-changed", "value", nextProf.name());
                    saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                    markSkipNextClose(player);
                    plugin.getShopEditorListener().openEditorGUI(player, entity);
                }
                else if (entity instanceof ZombieVillager zv) {
                    int current = Arrays.asList(CUSTOM_PROFESSIONS).indexOf(zv.getVillagerProfession());
                    if (current == -1) current = 0;
                    int next = (current + 1) % CUSTOM_PROFESSIONS.length;
                    Villager.Profession nextProf = CUSTOM_PROFESSIONS[next];
                    
                    zv.setVillagerProfession(nextProf);
                    
                    ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                    if (sData != null) {
                        sData.setProfession(nextProf.name());
                        plugin.getShopDataManager().save(sData);
                    }
                    
                    Lang.send(player, "editor.profession-changed", "value", nextProf.name());
                    saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                    markSkipNextClose(player);
                    plugin.getShopEditorListener().openEditorGUI(player, entity);
                }
            }
            else if (slot == SLOT_TYPE) {
                if (entity instanceof Villager v) {
                    int current = Arrays.asList(CUSTOM_TYPES).indexOf(v.getVillagerType());
                    if (current == -1) current = 0;
                    int next = (current + 1) % CUSTOM_TYPES.length;
                    Villager.Type nextType = CUSTOM_TYPES[next];
                    
                    v.setVillagerType(nextType);
                    
                    ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                    if (sData != null) {
                        sData.setVillagerType(nextType.name());
                        plugin.getShopDataManager().save(sData);
                    }
                    
                    Lang.send(player, "editor.villager-type-changed", "value", nextType.name());
                    saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                    markSkipNextClose(player);
                    plugin.getShopEditorListener().openEditorGUI(player, entity);
                }
            }
            else if (slot == SLOT_BABY) {
                if (entity instanceof Ageable ageable) {
                    ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                    if (ageable.isAdult()) { 
                        ageable.setBaby(); 
                        if(sData != null) sData.setBaby(true); 
                        Lang.send(player, "editor.baby-mode"); 
                    } else { 
                        ageable.setAdult(); 
                        if(sData != null) sData.setBaby(false); 
                        Lang.send(player, "editor.adult-mode"); 
                    }
                    if (sData != null) plugin.getShopDataManager().save(sData);
                    saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                    markSkipNextClose(player);
                    plugin.getShopEditorListener().openEditorGUI(player, entity);
                }
            }
            else if (slot == SLOT_TELEPORT) {
                player.closeInventory();
                plugin.getTeleportListener().startTeleportMode(player, entity.getUniqueId());
            }
            else if (slot == SLOT_DELETE) {
                ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                if (data != null) plugin.getShopDataManager().delete(data);
                entity.remove();
                clearEditingEntity(player);
                player.closeInventory();
                Lang.send(player, "editor.deleted");
            }
            else if (slot == SLOT_NEXT_PAGE) {
                int oldPage = plugin.getPaginationManager().getPage(player);
                if (oldPage + 1 >= MAX_PAGES) return;
                saveAllTradesFromPage(topInv, entity, oldPage, player);
                plugin.getPaginationManager().setPage(player, oldPage + 1);
                markSkipNextClose(player);
                plugin.getShopEditorListener().openEditorGUI(player, entity);
            }
            else if (slot == SLOT_PREV_PAGE) {
                int oldPage = plugin.getPaginationManager().getPage(player);
                if (oldPage <= 0) return;
                saveAllTradesFromPage(topInv, entity, oldPage, player);
                plugin.getPaginationManager().setPage(player, oldPage - 1);
                markSkipNextClose(player);
                plugin.getShopEditorListener().openEditorGUI(player, entity);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        if (skipNextClose.contains(player.getUniqueId())) {
            skipNextClose.remove(player.getUniqueId());
            return;
        }

        if (!EditorGuiHolder.is(event.getView().getTopInventory())) return;

        Entity entity = getEditingEntity(player);
        if (entity == null) { clearEditingEntity(player); return; }

        int pageIndex = plugin.getPaginationManager().getPage(player);
        saveAllTradesFromPage(event.getView().getTopInventory(), entity, pageIndex, player);
        clearEditingEntity(player);
    }

    private void saveAllTradesFromPage(Inventory topInv, Entity entity, int pageIndex, Player player) {
        ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
        if (data == null) return;

        List<MerchantRecipe> recipes = new ArrayList<>(data.getRecipes());
        int pageStart = pageIndex * TRADES_PER_PAGE;
        int added = 0, updated = 0, removed = 0;

        for (int col = 0; col < TRADES_PER_PAGE; col++) {
            int globalIndex = pageStart + col;

            ItemStack result = topInv.getItem(getResultSlot(col));
            ItemStack cost1  = topInv.getItem(getCost1Slot(col));
            ItemStack cost2  = topInv.getItem(getCost2Slot(col));

            boolean hasResult = result != null && !result.getType().isAir();
            boolean hasCost1  = cost1  != null && !cost1.getType().isAir();
            boolean hasCost2  = cost2  != null && !cost2.getType().isAir();

            if (!hasResult) {
                if (globalIndex < recipes.size() && recipes.get(globalIndex) != null) {
                    recipes.set(globalIndex, null);
                    removed++;
                }
                continue;
            }

            if (!hasCost1 && !hasCost2) {
                if (globalIndex < recipes.size() && recipes.get(globalIndex) != null) {
                    recipes.set(globalIndex, null);
                    removed++;
                }
                continue;
            }

            MerchantRecipe recipe = new MerchantRecipe(result.clone(), Integer.MAX_VALUE);
            
            if (hasCost1 && hasCost2) {
                recipe.addIngredient(cost1.clone());
                recipe.addIngredient(cost2.clone());
            } 
            else if (hasCost1) {
                recipe.addIngredient(cost1.clone());
            } 
            else {
                // Only the optional second slot was filled. A trade needs a first ingredient,
                // so it is stored as the first (and only) ingredient.
                recipe.addIngredient(cost2.clone());
            }

            while (recipes.size() <= globalIndex) recipes.add(null);
            boolean wasEmpty = recipes.get(globalIndex) == null;
            recipes.set(globalIndex, recipe);
            
            if (wasEmpty) added++; 
            else updated++;
        }
        recipes.removeIf(Objects::isNull);

        data.setRecipes(recipes);
        plugin.getShopDataManager().save(data);

        if (player != null && (added + updated + removed > 0)) {
            Lang.send(player, "editor.page-saved", "page", pageIndex + 1,
                    "added", added, "updated", updated, "removed", removed);
        }
    }
}