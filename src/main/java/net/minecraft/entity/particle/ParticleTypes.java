package net.minecraft.entity.particle;

import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class ParticleTypes {
    public static final SimpleParticleType AMBIENT_ENTITY_EFFECT;
    public static final SimpleParticleType ANGRY_VILLAGER;
    public static final SimpleParticleType BARRIER;
    public static final ParticleType<BlockParticleOptions> BLOCK;
    public static final SimpleParticleType BUBBLE;
    public static final SimpleParticleType BUBBLE_COLUMN_UP;
    public static final SimpleParticleType CLOUD;
    public static final SimpleParticleType CRIT;
    public static final SimpleParticleType DAMAGE_INDICATOR;
    public static final SimpleParticleType DRAGON_BREATH;
    public static final SimpleParticleType DRIPPING_LAVA;
    public static final SimpleParticleType DRIPPING_WATER;
    public static final ParticleType<DustParticleOptions> DUST;
    public static final SimpleParticleType EFFECT;
    public static final SimpleParticleType ELDER_GUARDIAN;
    public static final SimpleParticleType ENCHANTED_HIT;
    public static final SimpleParticleType ENCHANT;
    public static final SimpleParticleType END_ROD;
    public static final SimpleParticleType ENTITY_EFFECT;
    public static final SimpleParticleType EXPLOSION_EMITTER;
    public static final SimpleParticleType EXPLOSION;
    public static final ParticleType<BlockParticleOptions> FALLING_DUST;
    public static final SimpleParticleType FIREWORK;
    public static final SimpleParticleType FISHING;
    public static final SimpleParticleType FLAME;
    public static final SimpleParticleType HAPPY_VILLAGER;
    public static final SimpleParticleType HEART;
    public static final SimpleParticleType INSTANT_EFFECT;
    public static final ParticleType<ItemParticleOptions> ITEM;
    public static final SimpleParticleType ITEM_SLIME;
    public static final SimpleParticleType ITEM_SNOWBALL;
    public static final SimpleParticleType LARGE_SMOKE;
    public static final SimpleParticleType LAVA;
    public static final SimpleParticleType MYCELIUM;
    public static final SimpleParticleType NOTE;
    public static final SimpleParticleType POOF;
    public static final SimpleParticleType PORTAL;
    public static final SimpleParticleType RAIN;
    public static final SimpleParticleType SMOKE;
    public static final SimpleParticleType SPIT;
    public static final SimpleParticleType SWEEP_ATTACK;
    public static final SimpleParticleType TOTEM_OF_UNDYING;
    public static final SimpleParticleType SUSPENDED;
    public static final SimpleParticleType SPLASH;
    public static final SimpleParticleType WITCH;
    public static final SimpleParticleType BUBBLE_POP;
    public static final SimpleParticleType CURRENT_DOWN;
    public static final SimpleParticleType SQUID_INK;
    public static final SimpleParticleType NAUTILUS;
    public static final SimpleParticleType DOLPHIN;

    private static <T extends ParticleType<?>> T getOrThrow(String string) {
        T particleType = (T)Registry.PARTICLE_TYPE.get(new Identifier(string));
        if (particleType == null) {
            throw new IllegalStateException("Invalid or unknown particle type: " + string);
        } else {
            return particleType;
        }
    }

    static {
        if (!Bootstrap.isInitialized()) {
            throw new RuntimeException("Accessed particles before Bootstrap!");
        }

        AMBIENT_ENTITY_EFFECT = getOrThrow("ambient_entity_effect");
        ANGRY_VILLAGER = getOrThrow("angry_villager");
        BARRIER = getOrThrow("barrier");
        BLOCK = getOrThrow("block");
        BUBBLE = getOrThrow("bubble");
        BUBBLE_COLUMN_UP = getOrThrow("bubble_column_up");
        CLOUD = getOrThrow("cloud");
        CRIT = getOrThrow("crit");
        DAMAGE_INDICATOR = getOrThrow("damage_indicator");
        DRAGON_BREATH = getOrThrow("dragon_breath");
        DRIPPING_LAVA = getOrThrow("dripping_lava");
        DRIPPING_WATER = getOrThrow("dripping_water");
        DUST = getOrThrow("dust");
        EFFECT = getOrThrow("effect");
        ELDER_GUARDIAN = getOrThrow("elder_guardian");
        ENCHANTED_HIT = getOrThrow("enchanted_hit");
        ENCHANT = getOrThrow("enchant");
        END_ROD = getOrThrow("end_rod");
        ENTITY_EFFECT = getOrThrow("entity_effect");
        EXPLOSION_EMITTER = getOrThrow("explosion_emitter");
        EXPLOSION = getOrThrow("explosion");
        FALLING_DUST = getOrThrow("falling_dust");
        FIREWORK = getOrThrow("firework");
        FISHING = getOrThrow("fishing");
        FLAME = getOrThrow("flame");
        HAPPY_VILLAGER = getOrThrow("happy_villager");
        HEART = getOrThrow("heart");
        INSTANT_EFFECT = getOrThrow("instant_effect");
        ITEM = getOrThrow("item");
        ITEM_SLIME = getOrThrow("item_slime");
        ITEM_SNOWBALL = getOrThrow("item_snowball");
        LARGE_SMOKE = getOrThrow("large_smoke");
        LAVA = getOrThrow("lava");
        MYCELIUM = getOrThrow("mycelium");
        NOTE = getOrThrow("note");
        POOF = getOrThrow("poof");
        PORTAL = getOrThrow("portal");
        RAIN = getOrThrow("rain");
        SMOKE = getOrThrow("smoke");
        SPIT = getOrThrow("spit");
        SWEEP_ATTACK = getOrThrow("sweep_attack");
        TOTEM_OF_UNDYING = getOrThrow("totem_of_undying");
        SUSPENDED = getOrThrow("underwater");
        SPLASH = getOrThrow("splash");
        WITCH = getOrThrow("witch");
        BUBBLE_POP = getOrThrow("bubble_pop");
        CURRENT_DOWN = getOrThrow("current_down");
        SQUID_INK = getOrThrow("squid_ink");
        NAUTILUS = getOrThrow("nautilus");
        DOLPHIN = getOrThrow("dolphin");
    }
}

