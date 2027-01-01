package de.shop.commands;

import de.shop.VillagerShop;
import de.shop.data.ShopData;
import de.shop.data.ShopDataManager;
import de.shop.lang.Lang;
import de.shop.lang.LanguageManager;
import de.shop.listeners.ShopEditorListener;
import de.shop.platform.Platform;
import de.shop.util.MobExtras;
import de.shop.util.ShopEntityDefaults;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantRecipe;

import java.util.*;

public class ShopKeepCommand implements CommandExecutor, TabCompleter {

    public static final String PERM_ADMIN = "shopkeeperplus.admin";
    public static final String PERM_LANG = "shopkeeperplus.lang";

    private final VillagerShop plugin;

    public ShopKeepCommand(VillagerShop plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // /shopkeep lang is open to everybody (shopkeeperplus.lang, default: true) so that
        // customers can pick their own language. Everything else needs shopkeeperplus.admin.
        if (args.length >= 1 && args[0].equalsIgnoreCase("lang")) {
            if (!sender.hasPermission(PERM_LANG)) {
                Lang.send(sender, "general.no-permission");
                return true;
            }
            handleLang(sender, args);
            return true;
        }

        if (!sender.hasPermission(PERM_ADMIN)) {
            Lang.send(sender, "general.no-permission");
            return true;
        }

        if (!(sender instanceof Player player)) {
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                plugin.reloadPlugin();
                Lang.send(sender, "command.reloaded");
                return true;
            }
            Lang.send(sender, "general.players-only");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPlugin();
            Lang.send(player, "command.reloaded");
            return true;
        }

        if (args.length == 0) {
            spawnShopkeeper(player, EntityType.VILLAGER);
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("type")) {
            EntityType type;
            try { type = EntityType.valueOf(args[1].toUpperCase()); }
            catch (IllegalArgumentException e) { Lang.send(player, "command.invalid-entity", "entity", args[1]); return true; }

            if (!isValidShopEntity(type)) {
                Lang.send(player, "command.unsupported-entity", "type", type.name());
                return true;
            }
            spawnShopkeeper(player, type);
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("delete")) {
            deleteShopkeeper(player, args[1]);
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("movehere")) {
            moveHere(player, args[1]);
            return true;
        }

        if (args.length >= 3 && args[0].equalsIgnoreCase("rename")) {
            StringBuilder sb = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                if (i > 2) sb.append(" ");
                sb.append(args[i]);
            }
            renameShopkeeper(player, args[1], sb.toString());
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("tp")) {
            tpShopkeeper(player, args[1]);
            return true;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("changetype")) {
            changeType(player, args[1], args[2]);
            return true;
        }

        sendHelp(player);
        return true;
    }

    private void sendHelp(CommandSender s) {
        helpLine(s, "/shopkeep", "help.spawn");
        helpLine(s, "/shopkeep type <entity>", "help.type");
        helpLine(s, "/shopkeep delete <name>", "help.delete");
        helpLine(s, "/shopkeep movehere <name>", "help.movehere");
        helpLine(s, "/shopkeep tp <name>", "help.tp");
        helpLine(s, "/shopkeep rename <name> <newName>", "help.rename");
        helpLine(s, "/shopkeep changetype <name> <type>", "help.changetype");
        helpLine(s, "/shopkeep lang <Auto|Language>", "help.lang");
        helpLine(s, "/shopkeep reload", "help.reload");
    }

    private void helpLine(CommandSender s, String usage, String descKey) {
        s.sendMessage("§e" + usage + " §7- " + Lang.tr(s, descKey));
    }

    // ------------------------------------------------------------------ /shopkeep lang

    private void handleLang(CommandSender sender, String[] args) {
        LanguageManager lm = plugin.getLanguageManager();

        if (args.length < 2) {
            String code = lm.codeFor(sender);
            String mode = Lang.tr(sender, lm.hasManualChoice(sender) ? "language.mode-manual" : "language.mode-auto");
            Lang.send(sender, "language.current", "language", lm.nameOf(code), "code", code, "mode", mode);
            Lang.send(sender, "language.available", "list", lm.describeAll());
            Lang.send(sender, "language.usage");
            return;
        }

        String parsed = lm.parse(args[1]);
        if (parsed == null) {
            Lang.send(sender, "language.unknown", "input", args[1]);
            Lang.send(sender, "language.available", "list", lm.describeAll());
            return;
        }

        lm.setChoice(sender, parsed);
        if (parsed.equals(LanguageManager.AUTO)) {
            Lang.send(sender, "language.auto", "language", lm.nameOf(lm.codeFor(sender)));
        } else {
            Lang.send(sender, "language.set", "language", lm.nameOf(parsed), "code", parsed);
        }
    }

    // ------------------------------------------------------------------ sub-commands

    private void tpShopkeeper(Player player, String name) {
        if (name.endsWith(".yml")) name = name.substring(0, name.length() - 4);
        ShopData data = plugin.getShopDataManager().getByName(name);
        if (data == null) { Lang.send(player, "command.not-found", "name", name); return; }
        if (data.getLocation() == null) { Lang.send(player, "command.no-location"); return; }

        // Folia forbids synchronous teleports: the adapter uses teleportAsync there.
        final String shopName = name;
        plugin.scheduler().teleport(player, data.getLocation().clone())
                .thenRun(() -> Lang.send(player, "command.teleported", "name", shopName));
    }

    private void changeType(Player player, String name, String typeStr) {
        if (name.endsWith(".yml")) name = name.substring(0, name.length() - 4);
        ShopData data = plugin.getShopDataManager().getByName(name);
        if (data == null) { Lang.send(player, "command.not-found", "name", name); return; }

        EntityType type;
        try { type = EntityType.valueOf(typeStr.toUpperCase()); }
        catch (Exception e) { Lang.send(player, "command.invalid-type"); return; }

        if (!isValidShopEntity(type)) { Lang.send(player, "command.cannot-be-shopkeeper"); return; }

        data.setEntityType(type);
        final String typeName = type.name();
        // Removes the old entity on its own thread, then spawns the new one where the shop is.
        plugin.getShopDataManager().respawnReplacing(data,
                () -> Lang.send(player, "command.type-changed", "type", typeName));
    }

    private void moveHere(Player player, String name) {
        if (name.endsWith(".yml")) name = name.substring(0, name.length() - 4);
        ShopData data = plugin.getShopDataManager().getByName(name);
        if (data == null) { Lang.send(player, "command.not-found", "name", name); return; }

        data.setLocation(player.getLocation());
        final String shopName = name;
        plugin.getShopDataManager().respawnReplacing(data,
                () -> Lang.send(player, "command.moved", "name", shopName));
    }

    private void renameShopkeeper(Player player, String name, String newName) {
        if (name.endsWith(".yml")) name = name.substring(0, name.length() - 4);
        ShopData data = plugin.getShopDataManager().getByName(name);
        if (data == null) { Lang.send(player, "command.not-found", "name", name); return; }

        String colored = ChatColor.translateAlternateColorCodes('&', newName);
        data.setCustomName(colored);

        if (data.getEntityUuid() != null) {
            Entity e = Bukkit.getEntity(data.getEntityUuid());
            if (e instanceof Mob mob) {
                plugin.scheduler().runOnEntity(mob, () -> {
                    mob.setCustomName(colored);
                    mob.setCustomNameVisible(false);
                }, null);
            }
        }

        boolean renamed = plugin.getShopDataManager().renameFile(data, colored);
        plugin.getShopDataManager().save(data);

        Lang.send(player, "command.renamed", "name", colored);
        if (renamed) Lang.send(player, "command.renamed-file", "file", data.getFileName());
        else Lang.send(player, "command.rename-file-failed");
    }

    private void deleteShopkeeper(Player player, String name) {
        if (name.endsWith(".yml")) name = name.substring(0, name.length() - 4);
        ShopData data = plugin.getShopDataManager().getByName(name);
        if (data == null) { Lang.send(player, "command.not-found", "name", name); return; }

        if (data.getEntityUuid() != null) {
            Entity entity = Bukkit.getEntity(data.getEntityUuid());
            if (entity != null) plugin.scheduler().runOnEntity(entity, entity::remove, null);
        }

        plugin.getShopDataManager().delete(data);
        Lang.send(player, "command.deleted", "name", name);
    }

    private void spawnShopkeeper(Player player, EntityType type) {
        Location loc = player.getLocation();
        Entity entity;
        try {
            entity = Platform.spawnEntity(player.getWorld(), loc, type);
        } catch (Throwable t) {
            // e.g. hostile mobs cannot be created while the difficulty is Peaceful
            plugin.getLogger().warning("Could not spawn " + type + ": " + t);
            entity = null;
        }
        if (entity == null) {
            Lang.send(player, "command.spawn-failed", "type", type.name());
            return;
        }
        entity.setPersistent(true);
        // Vanilla spawn gear must not mix with what the owner configures in the Equipment GUI.
        ShopEntityDefaults.clearVanillaEquipment(entity);
        ShopEditorListener.markAsShopkeeper(entity, plugin);

        if (entity instanceof Mob mob) {
            mob.setAI(false);
            mob.setInvulnerable(true);
            mob.setSilent(true);
            mob.setCollidable(false);
            mob.setTarget(null);
            mob.setCustomName(ShopDataManager.DEFAULT_NAME);
            mob.setCustomNameVisible(false);
            mob.setRemoveWhenFarAway(false);

            if (mob instanceof org.bukkit.entity.ZombieVillager zv) {
                Platform.preventDaylightBurning(zv);
                zv.setCanBreakDoors(false);
            }
        }

        if (entity instanceof Villager villager) {
            villager.setProfession(Villager.Profession.WEAPONSMITH);
            villager.setVillagerLevel(1);
        }

        if (entity instanceof org.bukkit.entity.Ageable ageable) {
            ageable.setAdult();
        }

        ShopEntityDefaults.lockDown(entity);

        List<MerchantRecipe> recipes = new ArrayList<>();
        MerchantRecipe r1 = new MerchantRecipe(new ItemStack(Material.DIAMOND_SWORD), Integer.MAX_VALUE);
        r1.addIngredient(new ItemStack(Material.DIAMOND, 5));
        recipes.add(r1);

        MerchantRecipe r2 = new MerchantRecipe(new ItemStack(Material.ENCHANTED_BOOK), Integer.MAX_VALUE);
        r2.addIngredient(new ItemStack(Material.EMERALD, 3));
        r2.addIngredient(new ItemStack(Material.BOOK, 1));
        recipes.add(r2);

        if (entity instanceof Merchant merchant) {
            merchant.setRecipes(recipes);
        }

        String fileName = plugin.getShopDataManager().generateUniqueFileName();
        ShopData data = new ShopData(fileName);
        data.setEntityUuid(entity.getUniqueId());
        data.setEntityType(type);
        data.setLocation(entity.getLocation());
        data.setRecipes(recipes);
        data.setCurrentPage(0);
        data.setCustomName(null);
        MobExtras.applyOrCapture(entity, data);

        plugin.getShopDataManager().save(data);
        plugin.getShopDataManager().register(data);

        Lang.send(player, "command.created");
        Lang.send(player, "command.saved-as", "file", fileName);
    }

    private boolean isValidShopEntity(EntityType type) {
        return type.isAlive() && type.isSpawnable() && type != EntityType.PLAYER;
    }

    // ------------------------------------------------------------------ tab completion

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        boolean admin = sender.hasPermission(PERM_ADMIN);
        boolean lang = sender.hasPermission(PERM_LANG);

        if (args.length == 1) {
            List<String> subs = new ArrayList<>();
            if (admin) subs.addAll(List.of("type", "delete", "movehere", "tp", "rename", "changetype", "reload"));
            if (lang) subs.add("lang");
            return subs.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("lang")) {
            if (!lang) return List.of();
            List<String> options = new ArrayList<>();
            options.add("auto");
            options.addAll(plugin.getLanguageManager().codes());
            return options.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .toList();
        }

        if (!admin) return List.of();

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("type")) {
                return Arrays.stream(EntityType.values())
                        .filter(this::isValidShopEntity)
                        .map(EntityType::name)
                        .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                        .toList();
            }
            if (args[0].equalsIgnoreCase("delete") || args[0].equalsIgnoreCase("movehere")
                    || args[0].equalsIgnoreCase("tp") || args[0].equalsIgnoreCase("rename")
                    || args[0].equalsIgnoreCase("changetype")) {
                return plugin.getShopDataManager().getAllNames().stream()
                        .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                        .toList();
            }
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("changetype")) {
            return Arrays.stream(EntityType.values())
                    .filter(this::isValidShopEntity)
                    .map(EntityType::name)
                    .filter(n -> n.toLowerCase().startsWith(args[2].toLowerCase()))
                    .toList();
        }
        return List.of();
    }
}
