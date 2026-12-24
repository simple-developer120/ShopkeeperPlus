package de.shop.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Marks an inventory as a shop GUI, independent of any per-player state map. */
public class ShopGuiHolder implements InventoryHolder {
    private final boolean confirm;
    private Inventory inventory;

    /** @param confirm true for the buy-confirmation GUI, false for the trade list */
    public ShopGuiHolder(boolean confirm) { this.confirm = confirm; }

    public boolean isConfirm() { return confirm; }

    void setInventory(Inventory inventory) { this.inventory = inventory; }

    @Override
    public Inventory getInventory() { return inventory; }
}
