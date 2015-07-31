package net.minecraft.potion;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;

public class Potions {
    private static final Set<Potion> ALL;
    public static Potion WATER;
    public static Potion MUNDANE;
    public static Potion THICK;
    public static Potion AWKWARD;
    public static Potion NIGHT_VISION;
    public static Potion LONG_NIGHT_VISION;
    public static Potion INVISIBILITY;
    public static Potion LONG_INVISIBILITY;
    public static Potion LEAPING;
    public static Potion LONG_LEAPING;
    public static Potion STRONG_LEAPING;
    public static Potion FIRE_RESISTANCE;
    public static Potion LONG_FIRE_RESISTANCE;
    public static Potion SWIFTNESS;
    public static Potion LONG_SWIFTNESS;
    public static Potion STRONG_SWIFTNESS;
    public static Potion SLOWNESS;
    public static Potion LONG_SLOWNESS;
    public static Potion WATER_BREATHING;
    public static Potion LONG_WATER_BREATHING;
    public static Potion HEALING;
    public static Potion STRONG_HEALING;
    public static Potion HARMING;
    public static Potion STRONG_HARMING;
    public static Potion POISON;
    public static Potion LONG_POISON;
    public static Potion STRONG_POISON;
    public static Potion REGENERATION;
    public static Potion LONG_REGENERATION;
    public static Potion STRONG_REGENERATION;
    public static Potion STRENGTH;
    public static Potion LONG_STRENGTH;
    public static Potion STRONG_STRENGTH;
    public static Potion WEAKNESS;
    public static Potion LONG_WEAKNESS;

    private static Potion getOrThrow(String string) {
        Potion potion = Potion.REGISTRY.get(new Identifier(string));
        if (!ALL.add(potion)) {
            throw new IllegalStateException("Invalid Potion requested: " + string);
        } else {
            return potion;
        }
    }

    static {
        if (!Bootstrap.isInitialized()) {
            throw new RuntimeException("Accessed Potions before Bootstrap!");
        }

        ALL = Sets.newHashSet();
        WATER = getOrThrow("water");
        MUNDANE = getOrThrow("mundane");
        THICK = getOrThrow("thick");
        AWKWARD = getOrThrow("awkward");
        NIGHT_VISION = getOrThrow("night_vision");
        LONG_NIGHT_VISION = getOrThrow("long_night_vision");
        INVISIBILITY = getOrThrow("invisibility");
        LONG_INVISIBILITY = getOrThrow("long_invisibility");
        LEAPING = getOrThrow("leaping");
        LONG_LEAPING = getOrThrow("long_leaping");
        STRONG_LEAPING = getOrThrow("strong_leaping");
        FIRE_RESISTANCE = getOrThrow("fire_resistance");
        LONG_FIRE_RESISTANCE = getOrThrow("long_fire_resistance");
        SWIFTNESS = getOrThrow("swiftness");
        LONG_SWIFTNESS = getOrThrow("long_swiftness");
        STRONG_SWIFTNESS = getOrThrow("strong_swiftness");
        SLOWNESS = getOrThrow("slowness");
        LONG_SLOWNESS = getOrThrow("long_slowness");
        WATER_BREATHING = getOrThrow("water_breathing");
        LONG_WATER_BREATHING = getOrThrow("long_water_breathing");
        HEALING = getOrThrow("healing");
        STRONG_HEALING = getOrThrow("strong_healing");
        HARMING = getOrThrow("harming");
        STRONG_HARMING = getOrThrow("strong_harming");
        POISON = getOrThrow("poison");
        LONG_POISON = getOrThrow("long_poison");
        STRONG_POISON = getOrThrow("strong_poison");
        REGENERATION = getOrThrow("regeneration");
        LONG_REGENERATION = getOrThrow("long_regeneration");
        STRONG_REGENERATION = getOrThrow("strong_regeneration");
        STRENGTH = getOrThrow("strength");
        LONG_STRENGTH = getOrThrow("long_strength");
        STRONG_STRENGTH = getOrThrow("strong_strength");
        WEAKNESS = getOrThrow("weakness");
        LONG_WEAKNESS = getOrThrow("long_weakness");
        ALL.clear();
    }
}

