package de.shop.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Marks an inventory as the shopkeeper editor GUI.
 * Used instead of matching the (translated) inventory title.
 */
public class EditorGuiHolder implements InventoryHolder {
    private Inventory inventory;

    public void setInventory(Inventory inventory) { this.inventory = inventory; }

    @Override
    public Inventory getInventory() { return inventory; }

    public static boolean is(Inventory inv) {
        return inv != null && inv.getHolder() instanceof EditorGuiHolder;
    }
}
