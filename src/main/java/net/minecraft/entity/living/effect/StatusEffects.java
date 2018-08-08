package net.minecraft.entity.living.effect;

import javax.annotation.Nullable;
import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class StatusEffects {
    public static final StatusEffect SPEED;
    public static final StatusEffect SLOWNESS;
    public static final StatusEffect HASTE;
    public static final StatusEffect MINING_FATIGUE;
    public static final StatusEffect STRENGTH;
    public static final StatusEffect INSTANT_HEALTH;
    public static final StatusEffect INSTANT_DAMAGE;
    public static final StatusEffect JUMP_BOOST;
    public static final StatusEffect NAUSEA;
    public static final StatusEffect REGENERATION;
    public static final StatusEffect RESISTANCE;
    public static final StatusEffect FIRE_RESISTANCE;
    public static final StatusEffect WATER_BREATHING;
    public static final StatusEffect INVISIBILITY;
    public static final StatusEffect BLINDNESS;
    public static final StatusEffect NIGHT_VISION;
    public static final StatusEffect HUNGER;
    public static final StatusEffect WEAKNESS;
    public static final StatusEffect POISON;
    public static final StatusEffect WITHER;
    public static final StatusEffect HEALTH_BOOST;
    public static final StatusEffect ABSORPTION;
    public static final StatusEffect SATURATION;
    public static final StatusEffect GLOWING;
    public static final StatusEffect LEVITATION;
    public static final StatusEffect LUCK;
    public static final StatusEffect UNLUCK;
    public static final StatusEffect SLOW_FALLING;
    public static final StatusEffect CONDUIT_POWER;
    public static final StatusEffect DOLPHINS_GRACE;

    @Nullable
    private static StatusEffect getOrThrow(String string) {
        StatusEffect statusEffect = Registry.STATUS_EFFECT.get(new Identifier(string));
        if (statusEffect == null) {
            throw new IllegalStateException("Invalid MobEffect requested: " + string);
        } else {
            return statusEffect;
        }
    }

    static {
        if (!Bootstrap.isInitialized()) {
            throw new RuntimeException("Accessed MobEffects before Bootstrap!");
        }

        SPEED = getOrThrow("speed");
        SLOWNESS = getOrThrow("slowness");
        HASTE = getOrThrow("haste");
        MINING_FATIGUE = getOrThrow("mining_fatigue");
        STRENGTH = getOrThrow("strength");
        INSTANT_HEALTH = getOrThrow("instant_health");
        INSTANT_DAMAGE = getOrThrow("instant_damage");
        JUMP_BOOST = getOrThrow("jump_boost");
        NAUSEA = getOrThrow("nausea");
        REGENERATION = getOrThrow("regeneration");
        RESISTANCE = getOrThrow("resistance");
        FIRE_RESISTANCE = getOrThrow("fire_resistance");
        WATER_BREATHING = getOrThrow("water_breathing");
        INVISIBILITY = getOrThrow("invisibility");
        BLINDNESS = getOrThrow("blindness");
        NIGHT_VISION = getOrThrow("night_vision");
        HUNGER = getOrThrow("hunger");
        WEAKNESS = getOrThrow("weakness");
        POISON = getOrThrow("poison");
        WITHER = getOrThrow("wither");
        HEALTH_BOOST = getOrThrow("health_boost");
        ABSORPTION = getOrThrow("absorption");
        SATURATION = getOrThrow("saturation");
        GLOWING = getOrThrow("glowing");
        LEVITATION = getOrThrow("levitation");
        LUCK = getOrThrow("luck");
        UNLUCK = getOrThrow("unluck");
        SLOW_FALLING = getOrThrow("slow_falling");
        CONDUIT_POWER = getOrThrow("conduit_power");
        DOLPHINS_GRACE = getOrThrow("dolphins_grace");
    }
}

