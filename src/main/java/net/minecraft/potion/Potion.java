package net.minecraft.potion;

import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.DefaultedIdRegistry;

public class Potion {
    private static final Identifier EMPTY_ID = new Identifier("empty");
    public static final DefaultedIdRegistry<Identifier, Potion> REGISTRY = new DefaultedIdRegistry<>(EMPTY_ID);
    private final String name;
    private final ImmutableList<StatusEffectInstance> effects;

    public static Potion get(String string) {
        return REGISTRY.get(new Identifier(string));
    }

    public Potion(StatusEffectInstance... statusEffectInstances) {
        this(null, statusEffectInstances);
    }

    public Potion(@Nullable String string, StatusEffectInstance... statusEffectInstances) {
        this.name = string;
        this.effects = ImmutableList.copyOf(statusEffectInstances);
    }

    public String getName(String string) {
        return string + (this.name == null ? REGISTRY.getKey(this).getPath() : this.name);
    }

    public List<StatusEffectInstance> getEffects() {
        return this.effects;
    }

    public static void init() {
        register("empty", new Potion());
        register("water", new Potion());
        register("mundane", new Potion());
        register("thick", new Potion());
        register("awkward", new Potion());
        register("night_vision", new Potion(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 3600)));
        register("long_night_vision", new Potion("night_vision", new StatusEffectInstance(StatusEffects.NIGHT_VISION, 9600)));
        register("invisibility", new Potion(new StatusEffectInstance(StatusEffects.INVISIBILITY, 3600)));
        register("long_invisibility", new Potion("invisibility", new StatusEffectInstance(StatusEffects.INVISIBILITY, 9600)));
        register("leaping", new Potion(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 3600)));
        register("long_leaping", new Potion("leaping", new StatusEffectInstance(StatusEffects.JUMP_BOOST, 9600)));
        register("strong_leaping", new Potion("leaping", new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1800, 1)));
        register("fire_resistance", new Potion(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 3600)));
        register("long_fire_resistance", new Potion("fire_resistance", new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 9600)));
        register("swiftness", new Potion(new StatusEffectInstance(StatusEffects.SPEED, 3600)));
        register("long_swiftness", new Potion("swiftness", new StatusEffectInstance(StatusEffects.SPEED, 9600)));
        register("strong_swiftness", new Potion("swiftness", new StatusEffectInstance(StatusEffects.SPEED, 1800, 1)));
        register("slowness", new Potion(new StatusEffectInstance(StatusEffects.SLOWNESS, 1800)));
        register("long_slowness", new Potion("slowness", new StatusEffectInstance(StatusEffects.SLOWNESS, 4800)));
        register("strong_slowness", new Potion("slowness", new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4)));
        register(
            "turtle_master",
            new Potion("turtle_master", new StatusEffectInstance(StatusEffects.SLOWNESS, 1200, 3), new StatusEffectInstance(StatusEffects.RESISTANCE, 1200, 3))
        );
        register(
            "long_turtle_master",
            new Potion("turtle_master", new StatusEffectInstance(StatusEffects.SLOWNESS, 3600, 3), new StatusEffectInstance(StatusEffects.RESISTANCE, 3600, 3))
        );
        register(
            "strong_turtle_master",
            new Potion("turtle_master", new StatusEffectInstance(StatusEffects.SLOWNESS, 1200, 5), new StatusEffectInstance(StatusEffects.RESISTANCE, 1200, 5))
        );
        register("water_breathing", new Potion(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 3600)));
        register("long_water_breathing", new Potion("water_breathing", new StatusEffectInstance(StatusEffects.WATER_BREATHING, 9600)));
        register("healing", new Potion(new StatusEffectInstance(StatusEffects.INSTANT_HEALTH, 1)));
        register("strong_healing", new Potion("healing", new StatusEffectInstance(StatusEffects.INSTANT_HEALTH, 1, 1)));
        register("harming", new Potion(new StatusEffectInstance(StatusEffects.INSTANT_DAMAGE, 1)));
        register("strong_harming", new Potion("harming", new StatusEffectInstance(StatusEffects.INSTANT_DAMAGE, 1, 1)));
        register("poison", new Potion(new StatusEffectInstance(StatusEffects.POISON, 900)));
        register("long_poison", new Potion("poison", new StatusEffectInstance(StatusEffects.POISON, 1800)));
        register("strong_poison", new Potion("poison", new StatusEffectInstance(StatusEffects.POISON, 432, 1)));
        register("regeneration", new Potion(new StatusEffectInstance(StatusEffects.REGENERATION, 900)));
        register("long_regeneration", new Potion("regeneration", new StatusEffectInstance(StatusEffects.REGENERATION, 1800)));
        register("strong_regeneration", new Potion("regeneration", new StatusEffectInstance(StatusEffects.REGENERATION, 450, 1)));
        register("strength", new Potion(new StatusEffectInstance(StatusEffects.STRENGTH, 3600)));
        register("long_strength", new Potion("strength", new StatusEffectInstance(StatusEffects.STRENGTH, 9600)));
        register("strong_strength", new Potion("strength", new StatusEffectInstance(StatusEffects.STRENGTH, 1800, 1)));
        register("weakness", new Potion(new StatusEffectInstance(StatusEffects.WEAKNESS, 1800)));
        register("long_weakness", new Potion("weakness", new StatusEffectInstance(StatusEffects.WEAKNESS, 4800)));
        register("luck", new Potion("luck", new StatusEffectInstance(StatusEffects.LUCK, 6000)));
        register("slow_falling", new Potion(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 1800)));
        register("long_slow_falling", new Potion("slow_falling", new StatusEffectInstance(StatusEffects.SLOW_FALLING, 4800)));
        REGISTRY.validate();
    }

    protected static void register(String string, Potion potion) {
        REGISTRY.put(new Identifier(string), potion);
    }

    public boolean hasInstantEffects() {
        if (!this.effects.isEmpty()) {
            for (StatusEffectInstance statusEffectInstance : this.effects) {
                if (statusEffectInstance.getEffect().isInstant()) {
                    return true;
                }
            }
        }

        return false;
    }
}

