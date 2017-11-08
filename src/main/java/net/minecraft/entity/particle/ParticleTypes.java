package net.minecraft.entity.particle;

import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;

public class ParticleTypes {
    public static SimpleParticleType POOF;
    public static SimpleParticleType EXPLOSION;
    public static SimpleParticleType EXPLOSION_EMITTER;
    public static SimpleParticleType FIREWORK;
    public static SimpleParticleType BUBBLE;
    public static SimpleParticleType SPLASH;
    public static SimpleParticleType FISHING;
    public static SimpleParticleType SUSPENDED;
    public static SimpleParticleType SUSPENDED_DEPTH;
    public static SimpleParticleType CRIT;
    public static SimpleParticleType ENCHANTED_HIT;
    public static SimpleParticleType SMOKE;
    public static SimpleParticleType LARGE_SMOKE;
    public static SimpleParticleType EFFECT;
    public static SimpleParticleType INSTANT_EFFECT;
    public static SimpleParticleType ENTITY_EFFECT;
    public static SimpleParticleType AMBIENT_ENTITY_EFFECT;
    public static SimpleParticleType WITCH;
    public static SimpleParticleType DRIPPING_WATER;
    public static SimpleParticleType DRIPPING_LAVA;
    public static SimpleParticleType ANGRY_VILLAGER;
    public static SimpleParticleType HAPPY_VILLAGER;
    public static SimpleParticleType f_93330040;
    public static SimpleParticleType NOTE;
    public static SimpleParticleType PORTAL;
    public static SimpleParticleType ENCHANT;
    public static SimpleParticleType FLAME;
    public static SimpleParticleType LAVA;
    public static SimpleParticleType f_40185006;
    public static SimpleParticleType CLOUD;
    public static SimpleParticleType DUST;
    public static SimpleParticleType ITEM_SNOWBALL;
    public static SimpleParticleType f_91053180;
    public static SimpleParticleType ITEM_SLIME;
    public static SimpleParticleType HEART;
    public static SimpleParticleType BARRIER;
    public static ParticleType<ItemParticleOptions> ICONCRACK;
    public static ParticleType<BlockParticleOptions> BLOCKCRACK;
    public static ParticleType<BlockParticleOptions> BLOCK;
    public static SimpleParticleType RAIN;
    public static SimpleParticleType f_68885662;
    public static SimpleParticleType ELDER_GUARDIAN;
    public static SimpleParticleType DRAGON_BREATH;
    public static SimpleParticleType END_ROD;
    public static SimpleParticleType DAMAGE_INDICATOR;
    public static SimpleParticleType SWEEP_ATTACK;
    public static ParticleType<BlockParticleOptions> FALLING_DUST;
    public static SimpleParticleType TOTEM_OF_UNDYING;
    public static SimpleParticleType SPIT;

    private static <T extends ParticleType> T getOrThrow(String string) {
        T particleType = (T)ParticleType.BY_ID.get(new Identifier(string));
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

        POOF = getOrThrow("explode");
        EXPLOSION = getOrThrow("largeexplode");
        EXPLOSION_EMITTER = getOrThrow("hugeexplosion");
        FIREWORK = getOrThrow("fireworksSpark");
        BUBBLE = getOrThrow("bubble");
        SPLASH = getOrThrow("splash");
        FISHING = getOrThrow("wake");
        SUSPENDED = getOrThrow("suspended");
        SUSPENDED_DEPTH = getOrThrow("depthsuspend");
        CRIT = getOrThrow("crit");
        ENCHANTED_HIT = getOrThrow("magicCrit");
        SMOKE = getOrThrow("smoke");
        LARGE_SMOKE = getOrThrow("largesmoke");
        EFFECT = getOrThrow("spell");
        INSTANT_EFFECT = getOrThrow("instantSpell");
        ENTITY_EFFECT = getOrThrow("mobSpell");
        AMBIENT_ENTITY_EFFECT = getOrThrow("mobSpellAmbient");
        WITCH = getOrThrow("witchMagic");
        DRIPPING_WATER = getOrThrow("dripWater");
        DRIPPING_LAVA = getOrThrow("dripLava");
        ANGRY_VILLAGER = getOrThrow("angryVillager");
        HAPPY_VILLAGER = getOrThrow("happyVillager");
        f_93330040 = getOrThrow("townaura");
        NOTE = getOrThrow("note");
        PORTAL = getOrThrow("portal");
        ENCHANT = getOrThrow("enchantmenttable");
        FLAME = getOrThrow("flame");
        LAVA = getOrThrow("lava");
        f_40185006 = getOrThrow("footstep");
        CLOUD = getOrThrow("cloud");
        DUST = getOrThrow("reddust");
        ITEM_SNOWBALL = getOrThrow("snowballpoof");
        f_91053180 = getOrThrow("snowshovel");
        ITEM_SLIME = getOrThrow("slime");
        HEART = getOrThrow("heart");
        BARRIER = getOrThrow("barrier");
        ICONCRACK = getOrThrow("iconcrack");
        BLOCKCRACK = getOrThrow("blockcrack");
        BLOCK = getOrThrow("blockdust");
        RAIN = getOrThrow("droplet");
        f_68885662 = getOrThrow("take");
        ELDER_GUARDIAN = getOrThrow("mobappearance");
        DRAGON_BREATH = getOrThrow("dragonbreath");
        END_ROD = getOrThrow("endRod");
        DAMAGE_INDICATOR = getOrThrow("damageIndicator");
        SWEEP_ATTACK = getOrThrow("sweepAttack");
        FALLING_DUST = getOrThrow("fallingdust");
        TOTEM_OF_UNDYING = getOrThrow("totem");
        SPIT = getOrThrow("spit");
    }
}

