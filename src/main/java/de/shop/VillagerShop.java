package de.shop;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import de.shop.commands.ShopKeepCommand;
import de.shop.data.ShopData;
import de.shop.data.ShopDataManager;
import de.shop.lang.LanguageManager;
import de.shop.listeners.*;
import de.shop.platform.BukkitSchedulerAdapter;
import de.shop.platform.FoliaSchedulerAdapter;
import de.shop.platform.Platform;
import de.shop.platform.SchedulerAdapter;
import de.shop.platform.TaskHandle;
import de.shop.util.PaginationManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bstats.bukkit.Metrics;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

public class VillagerShop extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 36260;

    private static volatile VillagerShop instance;

    private SchedulerAdapter scheduler;
    private LanguageManager languageManager;
    private PaginationManager paginationManager;
    private volatile ShopDataManager shopDataManager;
    private TeleportListener teleportListener;
    private ShopEditorListener shopEditorListener;
    private EditorGUIListener editorGUIListener;
    private EquipmentGUIListener equipmentGUIListener;
    private TaskHandle initialRespawnTask;
    private TaskHandle respawnTask;
    private TaskHandle lookTask;
    private volatile boolean respawnRunning = false;

    @Override
    public void onEnable() {
        instance = this;

        // Folia has region threads and no BukkitScheduler; everything else uses the main thread.
        this.scheduler = Platform.FOLIA
                ? new FoliaSchedulerAdapter(this)
                : new BukkitSchedulerAdapter(this);

        // Initialize bStats metrics (statistics must never be able to break the plugin)
        try {
            Metrics metrics = new Metrics(this, BSTATS_PLUGIN_ID);
        } catch (Throwable t) {
            getLogger().warning("bStats metrics could not be started: " + t.getMessage());
        }

        // Initialize
        this.languageManager = new LanguageManager(this);
        this.languageManager.reload();
        this.paginationManager = new PaginationManager();
        this.shopDataManager = new ShopDataManager(this);
        this.teleportListener = new TeleportListener(this);
        this.shopEditorListener = new ShopEditorListener(this);
        this.editorGUIListener = new EditorGUIListener(this);
        this.equipmentGUIListener = new EquipmentGUIListener(this);
        
        // Commands
        ShopKeepCommand cmd = new ShopKeepCommand(this);
        if (getCommand("shopkeep") != null) {
            getCommand("shopkeep").setExecutor(cmd);
            getCommand("shopkeep").setTabCompleter(cmd);
        }

        // Register Listeners (Only once!)
        getServer().getPluginManager().registerEvents(equipmentGUIListener, this);
        getServer().getPluginManager().registerEvents(shopEditorListener, this);
        getServer().getPluginManager().registerEvents(editorGUIListener, this);
        getServer().getPluginManager().registerEvents(new DeleteConfirmListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopkeeperGUIListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(teleportListener, this);
        getServer().getPluginManager().registerEvents(new OrphanCleanupListener(this), this);
        // Paper (and forks) deliver chat through AsyncChatEvent, Spigot through AsyncPlayerChatEvent.
        if (Platform.PAPER_CHAT_EVENT) {
            getServer().getPluginManager().registerEvents(new PaperChatInputListener(this), this);
        } else {
            getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);
        }

        // Start Tasks
        startTasks();

        checkForUpdates();

        getLogger().info("ShopKeeperPlus enabled! (platform: " + Platform.name() + ")");
    }

    private void startTasks() {
        // Delayed respawn on start and a repeating task. Both only DISPATCH work (see ShopDataManager),
        // so they are plain global tasks: the actual spawning runs on the region that owns each shop.
        initialRespawnTask = scheduler.runGlobalLater(this::runRespawn, 100L);
        respawnTask = scheduler.runGlobalTimer(this::runRespawn, 600L, 600L);

        // Task to make shopkeepers look at nearby players (dispatches one entity task per shopkeeper)
        lookTask = scheduler.runGlobalTimer(this::lookAtNearestPlayer, 5L, 5L);
    }

    private void cancelTasks() {
        if (initialRespawnTask != null) initialRespawnTask.cancel();
        if (respawnTask != null) respawnTask.cancel();
        if (lookTask != null) lookTask.cancel();
    }

    /**
     * ✅ Reloads the plugin data without restarting the server.
     */
    public void reloadPlugin() {
        // 1. Cancel existing tasks
        cancelTasks();

        // 2. Save current data
        if (shopDataManager != null) {
            for (var data : shopDataManager.getAll()) {
                shopDataManager.save(data);
            }
        }

        // 3. Remove all existing shopkeeper entities to avoid duplicates
        removeAllShopkeepers();

        // 4. Reload language files, then re-initialize Data Manager (loads YAML files from disk)
        if (languageManager != null) languageManager.reload();
        this.shopDataManager = new ShopDataManager(this);

        // 5. Restart tasks
        startTasks();

        getLogger().info("ShopKeeperPlus has been successfully reloaded.");
    }

    private void removeAllShopkeepers() {
        if (!Platform.FOLIA) {
            // Single main thread: scan every loaded entity (this also catches orphans).
            for (World world : Bukkit.getWorlds()) {
                for (Entity e : world.getEntities()) {
                    if (ShopEditorListener.isShopkeeper(e)) {
                        e.remove();
                    }
                }
            }
            return;
        }

        // Folia: a world cannot be scanned from one thread. Remove the entities we know by UUID, each one
        // on its own region thread. Orphans (marked entities without shop data) are removed by
        // OrphanCleanupListener when their chunk loads.
        if (shopDataManager == null) return;
        for (ShopData data : shopDataManager.getAll()) {
            UUID uuid = data.getEntityUuid();
            if (uuid == null) continue;
            Entity entity = Bukkit.getEntity(uuid);
            if (entity != null) scheduler.runOnEntity(entity, entity::remove, null);
        }
    }

    private void checkForUpdates() {
        scheduler.runAsync(() -> {
            try {
                URL url = new URL("https://api.modrinth.com/v2/project/shopkeeperplus/version");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("User-Agent", "ShopKeeperPlus/" + getDescription().getVersion() + " (UpdateChecker)");
                
                if (connection.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    JsonArray versions = JsonParser.parseReader(reader).getAsJsonArray();
                    
                    if (versions.size() > 0) {
                        JsonElement latest = versions.get(0);
                        String latestVersion = latest.getAsJsonObject().get("version_number").getAsString();
                        String currentVersion = getDescription().getVersion();
                        
                        if (isNewerVersion(latestVersion, currentVersion)) {
                            getLogger().warning("====================================");
                            getLogger().warning("A new version of ShopKeeperPlus is available!");
                            getLogger().warning("Current: " + currentVersion + " | Latest: " + latestVersion);
                            getLogger().warning("Download it from https://modrinth.com/plugin/shopkeeperplus/version/" + latestVersion);
                            getLogger().warning("====================================");
                        }
                    }
                    reader.close();
                }
                connection.disconnect();
            } catch (Exception ignored) {
            }
        });
    }

    /**
     * Global timer: finds each shopkeeper entity and hands it to the thread that owns it.
     * (The old implementation scanned every entity of every world, which is impossible on Folia.)
     */
    private void lookAtNearestPlayer() {
        if (Bukkit.getOnlinePlayers().isEmpty()) return;
        ShopDataManager manager = shopDataManager;
        if (manager == null) return;

        for (ShopData data : manager.getAll()) {
            UUID uuid = data.getEntityUuid();
            if (uuid == null) continue;
            Entity entity = Bukkit.getEntity(uuid);
            if (!(entity instanceof Mob mob)) continue;
            scheduler.runOnEntity(mob, () -> faceNearestPlayer(mob), null);
        }
    }

    /** Runs on the thread that owns {@code mob}. */
    private void faceNearestPlayer(Mob mob) {
        if (mob.isDead() || !ShopEditorListener.isShopkeeper(mob)) return;

        Player nearest = null;
        double nearestDist = 64.0; // squared distance: 8 blocks

        Location vLoc = mob.getLocation();
        for (Entity near : mob.getNearbyEntities(8, 8, 8)) {
            if (!(near instanceof Player p)) continue;
            if (p.isInvisible()) continue; // Ignore Vanished players
            double dist = p.getLocation().distanceSquared(vLoc);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = p;
            }
        }

        if (nearest != null) {
            Location pLoc = nearest.getLocation();
            double dx = pLoc.getX() - vLoc.getX();
            double dz = pLoc.getZ() - vLoc.getZ();
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            mob.setRotation(yaw, 0);
        }
    }

    /** True only if {@code latest} is a higher version than {@code current} (a dev build is not "outdated"). */
    static boolean isNewerVersion(String latest, String current) {
        int[] a = versionParts(latest);
        int[] b = versionParts(current);
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int[] versionParts(String version) {
        java.util.List<Integer> parts = new java.util.ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(version == null ? "" : version);
        while (m.find()) {
            try { parts.add(Integer.parseInt(m.group())); } catch (NumberFormatException ignored) { parts.add(0); }
        }
        return parts.stream().mapToInt(Integer::intValue).toArray();
    }

    private void runRespawn() {
        if (respawnRunning) return;
        respawnRunning = true;
        try { shopDataManager.respawnMissing(); }
        catch (Throwable t) { getLogger().severe("Respawn error: " + t.getMessage()); }
        finally { respawnRunning = false; }
    }

    @Override
    public void onDisable() {
        cancelTasks();

        if (shopDataManager != null)
            for (var data : shopDataManager.getAll()) shopDataManager.save(data);

        // On Folia nothing can be scheduled while the plugin is being disabled. The shopkeepers are
        // persistent entities, so they simply stay in the world and are matched again by UUID on the
        // next start (no duplicates: respawnMissing() only spawns when no entity with that UUID exists).
        if (!Platform.FOLIA) removeAllShopkeepers();

        if (scheduler != null) scheduler.cancelAll();

        getLogger().info("ShopKeeperPlus disabled.");
    }

    public static VillagerShop getInstance() { return instance; }
    public SchedulerAdapter scheduler() { return scheduler; }

    public LanguageManager getLanguageManager() { return languageManager; }
    public EquipmentGUIListener getEquipmentGUIListener() { return equipmentGUIListener; }
    public PaginationManager getPaginationManager() { return paginationManager; }
    public ShopDataManager getShopDataManager() { return shopDataManager; }
    public TeleportListener getTeleportListener() { return teleportListener; }
    public ShopEditorListener getShopEditorListener() { return shopEditorListener; }
    public EditorGUIListener getEditorGUIListener() { return editorGUIListener; }
}