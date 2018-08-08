package net.minecraft.enchantment;

import javax.annotation.Nullable;
import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class Enchantments {
    public static final Enchantment PROTECTION = getOrThrow("protection");
    public static final Enchantment FIRE_PROTECTION = getOrThrow("fire_protection");
    public static final Enchantment FEATHER_FALLING = getOrThrow("feather_falling");
    public static final Enchantment BLAST_PROTECTION = getOrThrow("blast_protection");
    public static final Enchantment PROJECTILE_PROTECTION = getOrThrow("projectile_protection");
    public static final Enchantment RESPIRATION = getOrThrow("respiration");
    public static final Enchantment AQUA_AFFINITY = getOrThrow("aqua_affinity");
    public static final Enchantment THORNS = getOrThrow("thorns");
    public static final Enchantment DEPTH_STRIDER = getOrThrow("depth_strider");
    public static final Enchantment FROST_WALKER = getOrThrow("frost_walker");
    public static final Enchantment BINDING_CURSE = getOrThrow("binding_curse");
    public static final Enchantment SHARPNESS = getOrThrow("sharpness");
    public static final Enchantment SMITE = getOrThrow("smite");
    public static final Enchantment BANE_OF_ARTHROPODS = getOrThrow("bane_of_arthropods");
    public static final Enchantment KNOCKBACK = getOrThrow("knockback");
    public static final Enchantment FIRE_ASPECT = getOrThrow("fire_aspect");
    public static final Enchantment LOOTING = getOrThrow("looting");
    public static final Enchantment SWEEPING = getOrThrow("sweeping");
    public static final Enchantment EFFICIENCY = getOrThrow("efficiency");
    public static final Enchantment SILK_TOUCH = getOrThrow("silk_touch");
    public static final Enchantment UNBREAKING = getOrThrow("unbreaking");
    public static final Enchantment FORTUNE = getOrThrow("fortune");
    public static final Enchantment POWER = getOrThrow("power");
    public static final Enchantment PUNCH = getOrThrow("punch");
    public static final Enchantment FLAME = getOrThrow("flame");
    public static final Enchantment INFINITY = getOrThrow("infinity");
    public static final Enchantment LUCK_OF_THE_SEA = getOrThrow("luck_of_the_sea");
    public static final Enchantment LURE = getOrThrow("lure");
    public static final Enchantment LOYALTY = getOrThrow("loyalty");
    public static final Enchantment IMPALING = getOrThrow("impaling");
    public static final Enchantment RIPTIDE = getOrThrow("riptide");
    public static final Enchantment CHANNELING = getOrThrow("channeling");
    public static final Enchantment MENDING = getOrThrow("mending");
    public static final Enchantment VANISHING_CURSE = getOrThrow("vanishing_curse");

    @Nullable
    private static Enchantment getOrThrow(String string) {
        Enchantment enchantment = Registry.ENCHANTMENT.get(new Identifier(string));
        if (enchantment == null) {
            throw new IllegalStateException("Invalid Enchantment requested: " + string);
        } else {
            return enchantment;
        }
    }

    static {
        if (!Bootstrap.isInitialized()) {
            throw new RuntimeException("Accessed Enchantments before Bootstrap!");
        }
    }
}

