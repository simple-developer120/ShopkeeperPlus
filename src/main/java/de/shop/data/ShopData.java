package de.shop.data;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.MerchantRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public class ShopData {
    // Shop data is read and written from different threads on Folia (region threads, command
    // threads, async chat), so every field is volatile and the equipment map is concurrent.
    private volatile String fileName;
    private volatile String customName;
    private volatile UUID entityUuid;
    private volatile EntityType entityType;
    private volatile Location location;
    private volatile List<MerchantRecipe> recipes = new ArrayList<>();
    private volatile int currentPage = 0;
    private volatile boolean tradesOpen = true;
    
    private volatile String profession = "WEAPONSMITH";
    private volatile boolean isBaby = false;
    private volatile String villagerType = "PLAINS";
    private volatile int villagerLevel = 1;

    // Mob specific extras (null = "not captured yet": the value is read from the freshly spawned entity)
    private volatile String horseColor;
    private volatile String horseStyle;
    private volatile String horseArmor;          // material name or "NONE"
    private volatile boolean saddle = false;
    private volatile String copperOxidation;     // weather state enum name

    private final Map<org.bukkit.inventory.EquipmentSlot, ItemStack> equipment = new java.util.concurrent.ConcurrentHashMap<>();

    public int getVillagerLevel() { return villagerLevel; }
    public void setVillagerLevel(int villagerLevel) { this.villagerLevel = villagerLevel; }

    public String getVillagerType() { return villagerType; }
    public void setVillagerType(String villagerType) { this.villagerType = villagerType; }
    
    public Map<org.bukkit.inventory.EquipmentSlot, ItemStack> getEquipment() {
        return equipment;
    }
    
    public ShopData(String fileName) { this.fileName = fileName; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getCustomName() { return customName; }
    public void setCustomName(String customName) { this.customName = customName; }

    public UUID getEntityUuid() { return entityUuid; }
    public void setEntityUuid(UUID entityUuid) { this.entityUuid = entityUuid; }

    public EntityType getEntityType() { return entityType; }
    public void setEntityType(EntityType entityType) { this.entityType = entityType; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public List<MerchantRecipe> getRecipes() { return recipes; }
    public void setRecipes(List<MerchantRecipe> recipes) { this.recipes = recipes; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public boolean isTradesOpen() { return tradesOpen; }
    public void setTradesOpen(boolean tradesOpen) { this.tradesOpen = tradesOpen; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public boolean isBaby() { return isBaby; }
    public void setBaby(boolean baby) { isBaby = baby; }

    public String getHorseColor() { return horseColor; }
    public void setHorseColor(String horseColor) { this.horseColor = horseColor; }
    public String getHorseStyle() { return horseStyle; }
    public void setHorseStyle(String horseStyle) { this.horseStyle = horseStyle; }
    public String getHorseArmor() { return horseArmor; }
    public void setHorseArmor(String horseArmor) { this.horseArmor = horseArmor; }
    public boolean hasSaddle() { return saddle; }
    public void setSaddle(boolean saddle) { this.saddle = saddle; }
    public String getCopperOxidation() { return copperOxidation; }
    public void setCopperOxidation(String copperOxidation) { this.copperOxidation = copperOxidation; }
}
