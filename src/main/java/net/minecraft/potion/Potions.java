package net.minecraft.potion;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class Potions {
    private static final Set<Potion> ALL;
    public static final Potion EMPTY;
    public static final Potion WATER;
    public static final Potion MUNDANE;
    public static final Potion THICK;
    public static final Potion AWKWARD;
    public static final Potion NIGHT_VISION;
    public static final Potion LONG_NIGHT_VISION;
    public static final Potion INVISIBILITY;
    public static final Potion LONG_INVISIBILITY;
    public static final Potion LEAPING;
    public static final Potion LONG_LEAPING;
    public static final Potion STRONG_LEAPING;
    public static final Potion FIRE_RESISTANCE;
    public static final Potion LONG_FIRE_RESISTANCE;
    public static final Potion SWIFTNESS;
    public static final Potion LONG_SWIFTNESS;
    public static final Potion STRONG_SWIFTNESS;
    public static final Potion SLOWNESS;
    public static final Potion LONG_SLOWNESS;
    public static final Potion STRONG_SLOWNESS;
    public static final Potion TURTLE_MASTER;
    public static final Potion LONG_TURTLE_MASTER;
    public static final Potion STRONG_TURTLE_MASTER;
    public static final Potion WATER_BREATHING;
    public static final Potion LONG_WATER_BREATHING;
    public static final Potion HEALING;
    public static final Potion STRONG_HEALING;
    public static final Potion HARMING;
    public static final Potion STRONG_HARMING;
    public static final Potion POISON;
    public static final Potion LONG_POISON;
    public static final Potion STRONG_POISON;
    public static final Potion REGENERATION;
    public static final Potion LONG_REGENERATION;
    public static final Potion STRONG_REGENERATION;
    public static final Potion STRENGTH;
    public static final Potion LONG_STRENGTH;
    public static final Potion STRONG_STRENGTH;
    public static final Potion WEAKNESS;
    public static final Potion LONG_WEAKNESS;
    public static final Potion SLOW_FALLING;
    public static final Potion LONG_FLOW_FALLING;

    private static Potion getOrThrow(String string) {
        Potion potion = Registry.POTION.getOrDefault(new Identifier(string));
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

        ALL = Sets.newHashSet((Potion)null);
        EMPTY = getOrThrow("empty");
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
        STRONG_SLOWNESS = getOrThrow("strong_slowness");
        TURTLE_MASTER = getOrThrow("turtle_master");
        LONG_TURTLE_MASTER = getOrThrow("long_turtle_master");
        STRONG_TURTLE_MASTER = getOrThrow("strong_turtle_master");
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
        SLOW_FALLING = getOrThrow("slow_falling");
        LONG_FLOW_FALLING = getOrThrow("long_slow_falling");
        ALL.clear();
    }
}

