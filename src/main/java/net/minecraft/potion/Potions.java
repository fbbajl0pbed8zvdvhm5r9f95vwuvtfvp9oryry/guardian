package net.minecraft.potion;

import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.util.registry.Registry;

public class Potions {
    public static final Potion EMPTY = m_88332807("empty", new Potion());
    public static final Potion WATER = m_88332807("water", new Potion());
    public static final Potion MUNDANE = m_88332807("mundane", new Potion());
    public static final Potion THICK = m_88332807("thick", new Potion());
    public static final Potion AWKWARD = m_88332807("awkward", new Potion());
    public static final Potion NIGHT_VISION = m_88332807("night_vision", new Potion(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 3600)));
    public static final Potion LONG_NIGHT_VISION = m_88332807(
        "long_night_vision", new Potion("night_vision", new StatusEffectInstance(StatusEffects.NIGHT_VISION, 9600))
    );
    public static final Potion INVISIBILITY = m_88332807("invisibility", new Potion(new StatusEffectInstance(StatusEffects.INVISIBILITY, 3600)));
    public static final Potion LONG_INVISIBILITY = m_88332807(
        "long_invisibility", new Potion("invisibility", new StatusEffectInstance(StatusEffects.INVISIBILITY, 9600))
    );
    public static final Potion LEAPING = m_88332807("leaping", new Potion(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 3600)));
    public static final Potion LONG_LEAPING = m_88332807("long_leaping", new Potion("leaping", new StatusEffectInstance(StatusEffects.JUMP_BOOST, 9600)));
    public static final Potion STRONG_LEAPING = m_88332807("strong_leaping", new Potion("leaping", new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1800, 1)));
    public static final Potion FIRE_RESISTANCE = m_88332807("fire_resistance", new Potion(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 3600)));
    public static final Potion LONG_FIRE_RESISTANCE = m_88332807(
        "long_fire_resistance", new Potion("fire_resistance", new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 9600))
    );
    public static final Potion SWIFTNESS = m_88332807("swiftness", new Potion(new StatusEffectInstance(StatusEffects.SPEED, 3600)));
    public static final Potion LONG_SWIFTNESS = m_88332807("long_swiftness", new Potion("swiftness", new StatusEffectInstance(StatusEffects.SPEED, 9600)));
    public static final Potion STRONG_SWIFTNESS = m_88332807(
        "strong_swiftness", new Potion("swiftness", new StatusEffectInstance(StatusEffects.SPEED, 1800, 1))
    );
    public static final Potion SLOWNESS = m_88332807("slowness", new Potion(new StatusEffectInstance(StatusEffects.SLOWNESS, 1800)));
    public static final Potion LONG_SLOWNESS = m_88332807("long_slowness", new Potion("slowness", new StatusEffectInstance(StatusEffects.SLOWNESS, 4800)));
    public static final Potion STRONG_SLOWNESS = m_88332807("strong_slowness", new Potion("slowness", new StatusEffectInstance(StatusEffects.SLOWNESS, 400, 3)));
    public static final Potion TURTLE_MASTER = m_88332807(
        "turtle_master",
        new Potion("turtle_master", new StatusEffectInstance(StatusEffects.SLOWNESS, 400, 3), new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 2))
    );
    public static final Potion LONG_TURTLE_MASTER = m_88332807(
        "long_turtle_master",
        new Potion("turtle_master", new StatusEffectInstance(StatusEffects.SLOWNESS, 800, 3), new StatusEffectInstance(StatusEffects.RESISTANCE, 800, 2))
    );
    public static final Potion STRONG_TURTLE_MASTER = m_88332807(
        "strong_turtle_master",
        new Potion("turtle_master", new StatusEffectInstance(StatusEffects.SLOWNESS, 400, 5), new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 3))
    );
    public static final Potion WATER_BREATHING = m_88332807("water_breathing", new Potion(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 3600)));
    public static final Potion LONG_WATER_BREATHING = m_88332807(
        "long_water_breathing", new Potion("water_breathing", new StatusEffectInstance(StatusEffects.WATER_BREATHING, 9600))
    );
    public static final Potion HEALING = m_88332807("healing", new Potion(new StatusEffectInstance(StatusEffects.INSTANT_HEALTH, 1)));
    public static final Potion STRONG_HEALING = m_88332807(
        "strong_healing", new Potion("healing", new StatusEffectInstance(StatusEffects.INSTANT_HEALTH, 1, 1))
    );
    public static final Potion HARMING = m_88332807("harming", new Potion(new StatusEffectInstance(StatusEffects.INSTANT_DAMAGE, 1)));
    public static final Potion STRONG_HARMING = m_88332807(
        "strong_harming", new Potion("harming", new StatusEffectInstance(StatusEffects.INSTANT_DAMAGE, 1, 1))
    );
    public static final Potion POISON = m_88332807("poison", new Potion(new StatusEffectInstance(StatusEffects.POISON, 900)));
    public static final Potion LONG_POISON = m_88332807("long_poison", new Potion("poison", new StatusEffectInstance(StatusEffects.POISON, 1800)));
    public static final Potion STRONG_POISON = m_88332807("strong_poison", new Potion("poison", new StatusEffectInstance(StatusEffects.POISON, 432, 1)));
    public static final Potion REGENERATION = m_88332807("regeneration", new Potion(new StatusEffectInstance(StatusEffects.REGENERATION, 900)));
    public static final Potion LONG_REGENERATION = m_88332807(
        "long_regeneration", new Potion("regeneration", new StatusEffectInstance(StatusEffects.REGENERATION, 1800))
    );
    public static final Potion STRONG_REGENERATION = m_88332807(
        "strong_regeneration", new Potion("regeneration", new StatusEffectInstance(StatusEffects.REGENERATION, 450, 1))
    );
    public static final Potion STRENGTH = m_88332807("strength", new Potion(new StatusEffectInstance(StatusEffects.STRENGTH, 3600)));
    public static final Potion LONG_STRENGTH = m_88332807("long_strength", new Potion("strength", new StatusEffectInstance(StatusEffects.STRENGTH, 9600)));
    public static final Potion STRONG_STRENGTH = m_88332807(
        "strong_strength", new Potion("strength", new StatusEffectInstance(StatusEffects.STRENGTH, 1800, 1))
    );
    public static final Potion WEAKNESS = m_88332807("weakness", new Potion(new StatusEffectInstance(StatusEffects.WEAKNESS, 1800)));
    public static final Potion LONG_WEAKNESS = m_88332807("long_weakness", new Potion("weakness", new StatusEffectInstance(StatusEffects.WEAKNESS, 4800)));
    public static final Potion LUCK = m_88332807("luck", new Potion("luck", new StatusEffectInstance(StatusEffects.LUCK, 6000)));
    public static final Potion SLOW_FALLING = m_88332807("slow_falling", new Potion(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 1800)));
    public static final Potion LONG_FLOW_FALLING = m_88332807(
        "long_slow_falling", new Potion("slow_falling", new StatusEffectInstance(StatusEffects.SLOW_FALLING, 4800))
    );

    private static Potion m_88332807(String string, Potion potion) {
        return Registry.register(Registry.POTION, string, potion);
    }
}

