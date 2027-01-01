package de.shop.listeners;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.gui.EditorGuiHolder;
import de.shop.gui.EquipmentGUI;
import de.shop.lang.Lang;
import de.shop.platform.SchedulerAdapter;
import de.shop.util.MobExtras;
import org.bukkit.Bukkit;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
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

    // Mob specific buttons. They share slot numbers with buttons of other mobs (a horse never has a
    // profession button), the click handler routes by entity type first.
    public static final int SLOT_SADDLE       = 39;  // all horse-like mobs (replaces the equipment button)
    public static final int SLOT_OXIDATION    = 40;  // copper golem
    public static final int SLOT_HORSE_COLOR  = 41;  // horse
    public static final int SLOT_HORSE_STYLE  = 42;  // horse
    public static final int SLOT_HORSE_ARMOR  = 43;  // horse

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

    // Inventory events of different players run on different region threads on Folia.
    private final Map<UUID, UUID> editingEntity = new java.util.concurrent.ConcurrentHashMap<>();
    private final Set<UUID> skipNextClose = java.util.concurrent.ConcurrentHashMap.newKeySet();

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
        if (e == null) return null;
        // Only inspect the entity's state if this thread owns it; otherwise the tasks below re-check.
        if (plugin.scheduler().isOwned(e) && e.isDead()) return null;
        return e;
    }

    /**
     * Runs {@code entityTask} on the thread that owns the shopkeeper, then {@code followUp} (GUI work,
     * messages) on the player's own thread. On Bukkit-style servers both run inline, in this order.
     * If the shopkeeper is gone the player gets the usual "not found" handling instead.
     */
    private void entityThen(Player player, Entity entity, Runnable entityTask, Runnable followUp, Inventory topInv) {
        SchedulerAdapter scheduler = plugin.scheduler();
        Runnable gone = () -> scheduler.runOnEntity(player, () -> shopkeeperGone(player), null);
        scheduler.runOnEntity(entity, () -> {
            if (entity.isDead()) { gone.run(); return; }
            entityTask.run();
            if (followUp != null) {
                scheduler.runOnEntity(player, () -> {
                    // The player may have closed the editor while we were waiting for another region.
                    if (topInv != null && !EditorGuiHolder.is(player.getOpenInventory().getTopInventory())) return;
                    followUp.run();
                }, null);
            }
        }, gone);
    }

    private void shopkeeperGone(Player player) {
        skipNextClose.remove(player.getUniqueId());
        player.closeInventory();
        Lang.send(player, "general.shopkeeper-not-found");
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

            if (handleMobExtras(player, entity, slot, topInv)) return;

            if (slot == SLOT_ARMOR) {
                if (entity instanceof org.bukkit.entity.LivingEntity) {
                    // The close below skips the normal save: save now, otherwise everything the
                    // player placed in the editor (trades, loose items) would be lost.
                    saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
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
                        final int level = nextLevel;

                        sData.setVillagerLevel(level);
                        plugin.getShopDataManager().save(sData);
                        saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                        markSkipNextClose(player);
                        entityThen(player, entity, () -> {
                            v.setVillagerLevel(level);
                            if (v.getVillagerExperience() == 0) v.setVillagerExperience(1);
                        }, () -> plugin.getShopEditorListener().openEditorGUI(player, entity), null);
                    }
                }
            }
            else if (slot == SLOT_PROFESSION) {
                if (entity instanceof Villager || entity instanceof ZombieVillager) {
                    final String[] chosen = new String[1];
                    entityThen(player, entity, () -> {
                        Villager.Profession currentProf = (entity instanceof Villager v)
                                ? v.getProfession()
                                : ((ZombieVillager) entity).getVillagerProfession();
                        int current = Arrays.asList(CUSTOM_PROFESSIONS).indexOf(currentProf);
                        if (current == -1) current = 0;
                        int next = (current + 1) % CUSTOM_PROFESSIONS.length;
                        Villager.Profession nextProf = CUSTOM_PROFESSIONS[next];

                        if (entity instanceof Villager v) v.setProfession(nextProf);
                        else ((ZombieVillager) entity).setVillagerProfession(nextProf);
                        chosen[0] = nextProf.name();

                        ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                        if (sData != null) {
                            sData.setProfession(nextProf.name());
                            plugin.getShopDataManager().save(sData);
                        }
                    }, () -> {
                        Lang.send(player, "editor.profession-changed", "value", chosen[0]);
                        saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                        markSkipNextClose(player);
                        plugin.getShopEditorListener().openEditorGUI(player, entity);
                    }, topInv);
                }
            }
            else if (slot == SLOT_TYPE) {
                if (entity instanceof Villager v) {
                    final String[] chosen = new String[1];
                    entityThen(player, entity, () -> {
                        int current = Arrays.asList(CUSTOM_TYPES).indexOf(v.getVillagerType());
                        if (current == -1) current = 0;
                        int next = (current + 1) % CUSTOM_TYPES.length;
                        Villager.Type nextType = CUSTOM_TYPES[next];

                        v.setVillagerType(nextType);
                        chosen[0] = nextType.name();

                        ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                        if (sData != null) {
                            sData.setVillagerType(nextType.name());
                            plugin.getShopDataManager().save(sData);
                        }
                    }, () -> {
                        Lang.send(player, "editor.villager-type-changed", "value", chosen[0]);
                        saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                        markSkipNextClose(player);
                        plugin.getShopEditorListener().openEditorGUI(player, entity);
                    }, topInv);
                }
            }
            else if (slot == SLOT_BABY) {
                if (entity instanceof Ageable ageable) {
                    final boolean[] nowBaby = new boolean[1];
                    entityThen(player, entity, () -> {
                        ShopData sData = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
                        if (ageable.isAdult()) {
                            ageable.setBaby();
                            if (sData != null) sData.setBaby(true);
                            nowBaby[0] = true;
                        } else {
                            ageable.setAdult();
                            if (sData != null) sData.setBaby(false);
                            nowBaby[0] = false;
                        }
                        if (sData != null) plugin.getShopDataManager().save(sData);
                    }, () -> {
                        Lang.send(player, nowBaby[0] ? "editor.baby-mode" : "editor.adult-mode");
                        saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                        markSkipNextClose(player);
                        plugin.getShopEditorListener().openEditorGUI(player, entity);
                    }, topInv);
                }
            }
            else if (slot == SLOT_TELEPORT) {
                player.closeInventory();
                plugin.getTeleportListener().startTeleportMode(player, entity.getUniqueId());
            }
            else if (slot == SLOT_DELETE) {
                // Ask first. Trades are saved now; items of incomplete columns are held back and only
                // handed to the player if they cancel (they are NOT returned when the shop is deleted).
                List<ItemStack> held = saveTrades(topInv, entity, plugin.getPaginationManager().getPage(player), player);
                markSkipNextClose(player);
                DeleteConfirmListener.open(plugin, player, entity, held);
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
        List<ItemStack> leftovers = saveTrades(topInv, entity, pageIndex, player);
        if (player != null) giveBack(player, leftovers);
    }

    /**
     * Saves the complete trades of the current page, empties the editable area and returns the items of
     * incomplete columns (the caller decides whether they go back to the player).
     */
    private List<ItemStack> saveTrades(Inventory topInv, Entity entity, int pageIndex, Player player) {
        ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());
        if (data == null) {
            return new ArrayList<>();
        }

        List<MerchantRecipe> recipes = new ArrayList<>(data.getRecipes());
        int pageStart = pageIndex * TRADES_PER_PAGE;
        int added = 0, updated = 0, removed = 0;
        // Items of columns that are not a complete trade. They are given back instead of being deleted.
        List<ItemStack> leftovers = new ArrayList<>();

        for (int col = 0; col < TRADES_PER_PAGE; col++) {
            int globalIndex = pageStart + col;

            ItemStack result = topInv.getItem(getResultSlot(col));
            ItemStack cost1  = topInv.getItem(getCost1Slot(col));
            ItemStack cost2  = topInv.getItem(getCost2Slot(col));

            boolean hasResult = result != null && !result.getType().isAir();
            boolean hasCost1  = cost1  != null && !cost1.getType().isAir();
            boolean hasCost2  = cost2  != null && !cost2.getType().isAir();

            if (!hasResult) {
                if (hasCost1) leftovers.add(cost1.clone());
                if (hasCost2) leftovers.add(cost2.clone());
                if (globalIndex < recipes.size() && recipes.get(globalIndex) != null) {
                    recipes.set(globalIndex, null);
                    removed++;
                }
                continue;
            }

            if (!hasCost1 && !hasCost2) {
                leftovers.add(result.clone());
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

        // Everything in the editable area is now either saved as a trade or collected in `leftovers`.
        // Empty it, so a later close/reopen of the same inventory can never hand anything back twice.
        for (int slot = 0; slot <= EDITABLE_MAX_SLOT; slot++) topInv.setItem(slot, null);

        if (player != null && (added + updated + removed > 0)) {
            Lang.send(player, "editor.page-saved", "page", pageIndex + 1,
                    "added", added, "updated", updated, "removed", removed);
        }
        return leftovers;
    }

    // ------------------------------------------------------------------ returning items

    /** Gives items back to the player's inventory; what does not fit is dropped at their feet. */
    void giveBack(Player player, List<ItemStack> items) {
        if (items.isEmpty()) return;
        Map<Integer, ItemStack> left = player.getInventory().addItem(items.toArray(new ItemStack[0]));
        for (ItemStack drop : left.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
        player.updateInventory();
        Lang.send(player, "editor.items-returned");
    }

    // ------------------------------------------------------------------ horse / copper golem buttons

    /**
     * Horse: saddle (slot 39, all horse-like mobs), colour / style / armor (41-43, horse only).
     * Copper golem: oxidation (slot 40). Returns true if the click belonged to one of those buttons.
     */
    private boolean handleMobExtras(Player player, Entity entity, int slot, Inventory topInv) {
        final boolean saddleButton = entity instanceof AbstractHorse && slot == SLOT_SADDLE;
        final boolean colorButton = entity instanceof Horse && slot == SLOT_HORSE_COLOR;
        final boolean styleButton = entity instanceof Horse && slot == SLOT_HORSE_STYLE;
        final boolean armorButton = entity instanceof Horse && slot == SLOT_HORSE_ARMOR;
        final boolean oxidationButton = MobExtras.isCopperGolem(entity) && slot == SLOT_OXIDATION;
        if (!(saddleButton || colorButton || styleButton || armorButton || oxidationButton)) return false;

        final String[] message = new String[2]; // [0] = message key, [1] = value
        entityThen(player, entity, () -> {
            ShopData data = plugin.getShopDataManager().getByEntity(entity.getUniqueId());

            if (saddleButton) {
                boolean on = MobExtras.toggleSaddle((AbstractHorse) entity);
                if (data != null) data.setSaddle(on);
                message[0] = on ? "editor.saddle-on" : "editor.saddle-off";
            } else if (colorButton) {
                String value = MobExtras.nextHorseColor((Horse) entity);
                if (data != null) data.setHorseColor(value);
                message[0] = "editor.horse-color-changed"; message[1] = value;
            } else if (styleButton) {
                String value = MobExtras.nextHorseStyle((Horse) entity);
                if (data != null) data.setHorseStyle(value);
                message[0] = "editor.horse-style-changed"; message[1] = value;
            } else if (armorButton) {
                String value = MobExtras.nextHorseArmor((Horse) entity);
                if (data != null) data.setHorseArmor(value);
                message[0] = "editor.horse-armor-changed"; message[1] = value;
            } else {
                String value = MobExtras.nextOxidation(entity);
                if (value != null) {
                    if (data != null) data.setCopperOxidation(value);
                    message[0] = "editor.oxidation-changed"; message[1] = value;
                }
            }
            if (data != null) plugin.getShopDataManager().save(data);
        }, () -> {
            if (message[0] != null) {
                if (message[1] != null) Lang.send(player, message[0], "value", message[1]);
                else Lang.send(player, message[0]);
            }
            saveAllTradesFromPage(topInv, entity, plugin.getPaginationManager().getPage(player), player);
            markSkipNextClose(player);
            plugin.getShopEditorListener().openEditorGUI(player, entity);
        }, topInv);
        return true;
    }
}
