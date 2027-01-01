package de.shop.listeners;

import de.shop.VillagerShop;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.block.BlockDispenseArmorEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.entity.EntityDeathEvent;

public class EntityProtectionListener implements Listener {

    private final VillagerShop plugin;

    public EntityProtectionListener(VillagerShop plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!isShopkeeper(event.getEntity())) return;
        event.setCancelled(true);
        if (event.getEntity() instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth());
        }
    }

    /**
     * Keeps zombie-type shopkeepers (e.g. zombie villagers) from burning in daylight. Paper additionally
     * has Zombie#setShouldBurnInDay, Spigot does not, so this event covers every platform.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityCombust(EntityCombustEvent event) {
        if (!isShopkeeper(event.getEntity())) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDeath(EntityDeathEvent event) {
        if (!isShopkeeper(event.getEntity())) return;
        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            event.setCancelled(false);
        }
    }

    // ------------------------------------------------------------------ keep the shopkeeper unchanged
    // The Equipment GUI is the only thing allowed to change what a shopkeeper wears or holds.

    /** A mob must not pick up items lying around and wear/hold them instead of the configured gear. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMobPickup(EntityPickupItemEvent event) {
        if (isShopkeeper(event.getEntity())) event.setCancelled(true);
    }

    /** Chickens still lay eggs with AI disabled, and other mobs can drop items as well. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMobDropItem(EntityDropItemEvent event) {
        if (isShopkeeper(event.getEntity())) event.setCancelled(true);
    }

    /** Cured zombie villagers, lightning, etc. would replace the entity (new UUID) and orphan the shop. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityTransform(EntityTransformEvent event) {
        if (isShopkeeper(event.getEntity())) event.setCancelled(true);
    }

    /** A fully oxidized copper golem turns itself into a statue block (and the shopkeeper disappears). */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (isShopkeeper(event.getEntity())) event.setCancelled(true);
    }

    /** Dispensers can equip armor onto a mob standing in front of them. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDispenseArmor(BlockDispenseArmorEvent event) {
        if (isShopkeeper(event.getTargetEntity())) event.setCancelled(true);
    }

    private boolean isShopkeeper(Entity entity) {
        return ShopEditorListener.isShopkeeper(entity);
    }
}
