package de.shop.util;

import de.shop.data.ShopData;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Per-mob extras of the editor: horse (armor, style, color, saddle) and copper golem (oxidation).
 *
 * <p>Every method that reads or writes an entity must run on the thread that owns the entity.
 * Horse code only uses API that exists on Spigot and Paper. The copper golem does not exist in the API
 * this plugin is compiled against, and Spigot and Paper expose its oxidation under different names, so
 * it is accessed reflectively and the button is only shown when the running server supports it.</p>
 */
public final class MobExtras {

    private MobExtras() {}

    public static final String NONE = "NONE";

    // ------------------------------------------------------------------ horse

    /** Armor choices: NONE first, then every horse armor material this server knows. */
    public static List<String> horseArmorChoices() {
        List<String> list = new ArrayList<>();
        list.add(NONE);
        for (String name : new String[]{"LEATHER_HORSE_ARMOR", "COPPER_HORSE_ARMOR", "IRON_HORSE_ARMOR",
                "GOLDEN_HORSE_ARMOR", "DIAMOND_HORSE_ARMOR", "NETHERITE_HORSE_ARMOR"}) {
            if (Material.matchMaterial(name) != null) list.add(name);
        }
        return list;
    }

    public static String horseColor(Horse horse) { return horse.getColor().name(); }

    public static String horseStyle(Horse horse) { return horse.getStyle().name(); }

    public static String horseArmor(Horse horse) {
        try {
            ItemStack armor = horse.getInventory().getArmor();
            return armor == null || armor.getType().isAir() ? NONE : armor.getType().name();
        } catch (Throwable t) {
            return NONE;
        }
    }

    public static boolean hasSaddle(AbstractHorse horse) {
        try {
            ItemStack saddle = horse.getInventory().getSaddle();
            return saddle != null && !saddle.getType().isAir();
        } catch (Throwable t) {
            return false;
        }
    }

    public static String nextHorseColor(Horse horse) {
        Horse.Color[] all = Horse.Color.values();
        Horse.Color next = all[(horse.getColor().ordinal() + 1) % all.length];
        horse.setColor(next);
        return next.name();
    }

    public static String nextHorseStyle(Horse horse) {
        Horse.Style[] all = Horse.Style.values();
        Horse.Style next = all[(horse.getStyle().ordinal() + 1) % all.length];
        horse.setStyle(next);
        return next.name();
    }

    public static String nextHorseArmor(Horse horse) {
        List<String> choices = horseArmorChoices();
        int idx = choices.indexOf(horseArmor(horse));
        String next = choices.get((idx + 1) % choices.size());
        setHorseArmor(horse, next);
        return next;
    }

    public static void setHorseArmor(Horse horse, String name) {
        try {
            Material mat = NONE.equals(name) ? null : Material.matchMaterial(name);
            horse.getInventory().setArmor(mat == null ? null : new ItemStack(mat));
        } catch (Throwable ignored) {
            // API missing on this server version: leave the armor alone
        }
    }

    public static boolean toggleSaddle(AbstractHorse horse) {
        boolean now = !hasSaddle(horse);
        setSaddle(horse, now);
        return now;
    }

    public static void setSaddle(AbstractHorse horse, boolean on) {
        try {
            horse.getInventory().setSaddle(on ? new ItemStack(Material.SADDLE) : null);
        } catch (Throwable ignored) {
            // API missing on this server version: leave the saddle alone
        }
    }

    /** Icon for the colour button: leather horse armor dyed like the horse. */
    public static ItemStack horseColorIcon(String colorName) {
        Material mat = Material.matchMaterial("LEATHER_HORSE_ARMOR");
        if (mat == null) mat = Material.LEATHER;
        ItemStack item = new ItemStack(mat);
        if (item.getItemMeta() instanceof LeatherArmorMeta meta) {
            meta.setColor(switch (colorName) {
                case "WHITE" -> Color.fromRGB(0xF2F2F2);
                case "CREAMY" -> Color.fromRGB(0xE8D5A8);
                case "CHESTNUT" -> Color.fromRGB(0x9A5B2E);
                case "BROWN" -> Color.fromRGB(0x6B4226);
                case "BLACK" -> Color.fromRGB(0x1E1E1E);
                case "GRAY" -> Color.fromRGB(0x8A8A8A);
                case "DARK_BROWN" -> Color.fromRGB(0x3E2616);
                default -> Color.fromRGB(0xA06540);
            });
            item.setItemMeta(meta);
        }
        return item;
    }

    // ------------------------------------------------------------------ copper golem

    private static final String[][] OXIDATION_ACCESSORS = {
            {"getWeatheringState", "setWeatheringState"}, // Paper
            {"getWeatherState", "setWeatherState"}        // Spigot
    };

    public static boolean isCopperGolem(Entity entity) {
        return entity != null && "COPPER_GOLEM".equals(entity.getType().name());
    }

    /** Current oxidation (weather) state, or null if this server's API has no enum based accessor. */
    public static String oxidation(Entity golem) {
        for (String[] pair : OXIDATION_ACCESSORS) {
            try {
                Method getter = golem.getClass().getMethod(pair[0]);
                if (!getter.getReturnType().isEnum()) continue;
                Object value = getter.invoke(golem);
                if (value instanceof Enum<?> e) return e.name();
            } catch (Throwable ignored) {
                // try the next accessor pair
            }
        }
        return null;
    }

    public static boolean oxidationSupported(Entity golem) {
        return oxidation(golem) != null;
    }

    /** Applies a stored state; returns false if unsupported or the name is unknown. */
    public static boolean setOxidation(Entity golem, String name) {
        if (name == null) return false;
        for (String[] pair : OXIDATION_ACCESSORS) {
            try {
                Method getter = golem.getClass().getMethod(pair[0]);
                if (!getter.getReturnType().isEnum()) continue;
                Method setter = findSetter(golem.getClass(), pair[1], getter.getReturnType());
                if (setter == null) continue;
                for (Object constant : getter.getReturnType().getEnumConstants()) {
                    if (((Enum<?>) constant).name().equals(name)) {
                        setter.invoke(golem, constant);
                        freezeOxidation(golem);
                        return true;
                    }
                }
            } catch (Throwable ignored) {
                // try the next accessor pair
            }
        }
        return false;
    }

    /**
     * Stops the golem from oxidizing any further. A fully oxidized copper golem turns into a statue
     * block after a while, which would destroy the shopkeeper, and the owner chooses the level anyway.
     * Paper: {@code setOxidizing(Oxidizing.waxed())}. Spigot: the next weathering tick is pushed to
     * "never". Returns true if one of the two worked.
     */
    public static boolean freezeOxidation(Entity golem) {
        if (!isCopperGolem(golem)) return false;
        try {
            for (Method setter : golem.getClass().getMethods()) {
                if (!setter.getName().equals("setOxidizing") || setter.getParameterCount() != 1) continue;
                Object waxed = setter.getParameterTypes()[0].getMethod("waxed").invoke(null);
                setter.invoke(golem, waxed);
                return true;
            }
        } catch (Throwable ignored) {
            // fall through to the Spigot variant
        }
        try {
            golem.getClass().getMethod("setNextWeatheringTick", long.class).invoke(golem, Long.MAX_VALUE);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Cheap periodic safety net (called from the respawn check, on the entity's thread). */
    public static void keepStable(Entity entity) {
        if (isCopperGolem(entity)) freezeOxidation(entity);
    }

    /** Moves to the next oxidation level; returns its name or null if unsupported. */
    public static String nextOxidation(Entity golem) {
        for (String[] pair : OXIDATION_ACCESSORS) {
            try {
                Method getter = golem.getClass().getMethod(pair[0]);
                if (!getter.getReturnType().isEnum()) continue;
                Method setter = findSetter(golem.getClass(), pair[1], getter.getReturnType());
                if (setter == null) continue;
                Object[] all = getter.getReturnType().getEnumConstants();
                int cur = ((Enum<?>) getter.invoke(golem)).ordinal();
                Object next = all[(cur + 1) % all.length];
                setter.invoke(golem, next);
                freezeOxidation(golem); // a state change can re-schedule the next weathering
                return ((Enum<?>) next).name();
            } catch (Throwable ignored) {
                // try the next accessor pair
            }
        }
        return null;
    }

    private static Method findSetter(Class<?> type, String name, Class<?> param) {
        for (Method m : type.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 1 && m.getParameterTypes()[0] == param) return m;
        }
        return null;
    }

    public static Material oxidationIcon(String state) {
        String s = state == null ? "" : state.toUpperCase();
        String mat = s.contains("OXIDIZED") ? "OXIDIZED_COPPER"
                : s.contains("WEATHERED") ? "WEATHERED_COPPER"
                : s.contains("EXPOSED") ? "EXPOSED_COPPER" : "COPPER_BLOCK";
        Material m = Material.matchMaterial(mat);
        return m != null ? m : Material.COPPER_INGOT;
    }

    // ------------------------------------------------------------------ persistence

    /**
     * Applies the stored extras to a freshly spawned entity. Values that were never stored (null) are
     * captured from the entity instead, so a respawn keeps the look the shop owner saw. Run on the
     * entity's thread. Returns true if {@code data} changed.
     */
    public static boolean applyOrCapture(Entity entity, ShopData data) {
        boolean changed = false;

        if (entity instanceof Horse horse) {
            if (data.getHorseColor() != null) {
                try { horse.setColor(Horse.Color.valueOf(data.getHorseColor())); } catch (IllegalArgumentException ignored) {}
            } else { data.setHorseColor(horseColor(horse)); changed = true; }

            if (data.getHorseStyle() != null) {
                try { horse.setStyle(Horse.Style.valueOf(data.getHorseStyle())); } catch (IllegalArgumentException ignored) {}
            } else { data.setHorseStyle(horseStyle(horse)); changed = true; }

            if (data.getHorseArmor() != null) setHorseArmor(horse, data.getHorseArmor());
            else { data.setHorseArmor(horseArmor(horse)); changed = true; }
        }

        if (entity instanceof AbstractHorse abstractHorse) {
            setSaddle(abstractHorse, data.hasSaddle());
        }

        if (isCopperGolem(entity)) {
            if (data.getCopperOxidation() != null) setOxidation(entity, data.getCopperOxidation());
            else {
                String current = oxidation(entity);
                if (current != null) { data.setCopperOxidation(current); changed = true; }
            }
            freezeOxidation(entity);
        }
        return changed;
    }
}
