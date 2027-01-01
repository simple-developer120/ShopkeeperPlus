package de.shop.util;

import org.bukkit.entity.Breedable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;

/**
 * Switches off the vanilla behaviours that could change a shopkeeper behind the owner's back
 * (picking up and wearing items, random spawn gear, growing up, breeding, dropping its gear).
 * Must run on the thread that owns the entity.
 */
public final class ShopEntityDefaults {

    private ShopEntityDefaults() {}

    /** Removes the random gear mobs get when they spawn, so only what the owner configured is worn. */
    public static void clearVanillaEquipment(Entity entity) {
        if (entity instanceof LivingEntity living) {
            EntityEquipment eq = living.getEquipment();
            if (eq != null) eq.clear();
        }
    }

    public static void lockDown(Entity entity) {
        if (entity instanceof LivingEntity living) {
            living.setCanPickupItems(false);

            EntityEquipment eq = living.getEquipment();
            if (eq != null) {
                eq.setHelmetDropChance(0f);
                eq.setChestplateDropChance(0f);
                eq.setLeggingsDropChance(0f);
                eq.setBootsDropChance(0f);
                eq.setItemInMainHandDropChance(0f);
                eq.setItemInOffHandDropChance(0f);
            }
        }

        if (entity instanceof Breedable breedable) {
            breedable.setAgeLock(true);   // a baby stays a baby, an adult never ages
            breedable.setBreed(false);
        }
    }
}
