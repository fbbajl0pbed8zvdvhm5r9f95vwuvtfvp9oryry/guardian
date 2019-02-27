package net.minecraft.entity.particle;

import net.minecraft.util.registry.Registry;

public class ParticleTypes {
    public static final SimpleParticleType AMBIENT_ENTITY_EFFECT = m_33457524("ambient_entity_effect", false);
    public static final SimpleParticleType ANGRY_VILLAGER = m_33457524("angry_villager", false);
    public static final SimpleParticleType BARRIER = m_33457524("barrier", false);
    public static final ParticleType<BlockParticleOptions> BLOCK = m_93178427("block", BlockParticleOptions.DESERIALIZER);
    public static final SimpleParticleType BUBBLE = m_33457524("bubble", false);
    public static final SimpleParticleType CLOUD = m_33457524("cloud", false);
    public static final SimpleParticleType CRIT = m_33457524("crit", false);
    public static final SimpleParticleType DAMAGE_INDICATOR = m_33457524("damage_indicator", true);
    public static final SimpleParticleType DRAGON_BREATH = m_33457524("dragon_breath", false);
    public static final SimpleParticleType DRIPPING_LAVA = m_33457524("dripping_lava", false);
    public static final SimpleParticleType FALLING_LAVA = m_33457524("falling_lava", false);
    public static final SimpleParticleType LANDING_LAVA = m_33457524("landing_lava", false);
    public static final SimpleParticleType DRIPPING_WATER = m_33457524("dripping_water", false);
    public static final SimpleParticleType FALLING_WATER = m_33457524("falling_water", false);
    public static final ParticleType<DustParticleOptions> DUST = m_93178427("dust", DustParticleOptions.DESERIALIZER);
    public static final SimpleParticleType EFFECT = m_33457524("effect", false);
    public static final SimpleParticleType ELDER_GUARDIAN = m_33457524("elder_guardian", true);
    public static final SimpleParticleType ENCHANTED_HIT = m_33457524("enchanted_hit", false);
    public static final SimpleParticleType ENCHANT = m_33457524("enchant", false);
    public static final SimpleParticleType END_ROD = m_33457524("end_rod", false);
    public static final SimpleParticleType ENTITY_EFFECT = m_33457524("entity_effect", false);
    public static final SimpleParticleType EXPLOSION_EMITTER = m_33457524("explosion_emitter", true);
    public static final SimpleParticleType EXPLOSION = m_33457524("explosion", true);
    public static final ParticleType<BlockParticleOptions> FALLING_DUST = m_93178427("falling_dust", BlockParticleOptions.DESERIALIZER);
    public static final SimpleParticleType FIREWORK = m_33457524("firework", false);
    public static final SimpleParticleType FISHING = m_33457524("fishing", false);
    public static final SimpleParticleType FLAME = m_33457524("flame", false);
    public static final SimpleParticleType FLASH = m_33457524("flash", false);
    public static final SimpleParticleType HAPPY_VILLAGER = m_33457524("happy_villager", false);
    public static final SimpleParticleType COMPOSTER = m_33457524("composter", false);
    public static final SimpleParticleType HEART = m_33457524("heart", false);
    public static final SimpleParticleType INSTANT_EFFECT = m_33457524("instant_effect", false);
    public static final ParticleType<ItemParticleOptions> ITEM = m_93178427("item", ItemParticleOptions.DESERIALIZER);
    public static final SimpleParticleType ITEM_SLIME = m_33457524("item_slime", false);
    public static final SimpleParticleType ITEM_SNOWBALL = m_33457524("item_snowball", false);
    public static final SimpleParticleType LARGE_SMOKE = m_33457524("large_smoke", false);
    public static final SimpleParticleType LAVA = m_33457524("lava", false);
    public static final SimpleParticleType MYCELIUM = m_33457524("mycelium", false);
    public static final SimpleParticleType NOTE = m_33457524("note", false);
    public static final SimpleParticleType POOF = m_33457524("poof", true);
    public static final SimpleParticleType PORTAL = m_33457524("portal", false);
    public static final SimpleParticleType RAIN = m_33457524("rain", false);
    public static final SimpleParticleType SMOKE = m_33457524("smoke", false);
    public static final SimpleParticleType SNEEZE = m_33457524("sneeze", false);
    public static final SimpleParticleType SPIT = m_33457524("spit", true);
    public static final SimpleParticleType SQUID_INK = m_33457524("squid_ink", true);
    public static final SimpleParticleType SWEEP_ATTACK = m_33457524("sweep_attack", true);
    public static final SimpleParticleType TOTEM_OF_UNDYING = m_33457524("totem_of_undying", false);
    public static final SimpleParticleType SUSPENDED = m_33457524("underwater", false);
    public static final SimpleParticleType SPLASH = m_33457524("splash", false);
    public static final SimpleParticleType WITCH = m_33457524("witch", false);
    public static final SimpleParticleType BUBBLE_POP = m_33457524("bubble_pop", false);
    public static final SimpleParticleType CURRENT_DOWN = m_33457524("current_down", false);
    public static final SimpleParticleType BUBBLE_COLUMN_UP = m_33457524("bubble_column_up", false);
    public static final SimpleParticleType NAUTILUS = m_33457524("nautilus", false);
    public static final SimpleParticleType DOLPHIN = m_33457524("dolphin", false);
    public static final SimpleParticleType CAMPFIRE_COSY_SMOKE = m_33457524("campfire_cosy_smoke", true);
    public static final SimpleParticleType CAMPFIRE_SIGNAL_SMOKE = m_33457524("campfire_signal_smoke", true);

    private static SimpleParticleType m_33457524(String string, boolean bl) {
        return Registry.register(Registry.PARTICLE_TYPE, string, new SimpleParticleType(bl));
    }

    private static <T extends ParticleOptions> ParticleType<T> m_93178427(String string, ParticleOptions.Deserializer<T> deserializer) {
        return Registry.register(Registry.PARTICLE_TYPE, string, new ParticleType<>(false, deserializer));
    }
}

