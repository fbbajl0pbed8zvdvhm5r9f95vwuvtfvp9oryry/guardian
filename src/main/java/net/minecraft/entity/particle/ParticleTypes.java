package net.minecraft.entity.particle;

import net.minecraft.util.registry.Registry;

public class ParticleTypes {
    public static final SimpleParticleType AMBIENT_ENTITY_EFFECT = m_8164984("ambient_entity_effect", false);
    public static final SimpleParticleType ANGRY_VILLAGER = m_8164984("angry_villager", false);
    public static final SimpleParticleType BARRIER = m_8164984("barrier", false);
    public static final ParticleType<BlockParticleOptions> BLOCK = m_0767510("block", BlockParticleOptions.DESERIALIZER);
    public static final SimpleParticleType BUBBLE = m_8164984("bubble", false);
    public static final SimpleParticleType CLOUD = m_8164984("cloud", false);
    public static final SimpleParticleType CRIT = m_8164984("crit", false);
    public static final SimpleParticleType DAMAGE_INDICATOR = m_8164984("damage_indicator", true);
    public static final SimpleParticleType DRAGON_BREATH = m_8164984("dragon_breath", false);
    public static final SimpleParticleType DRIPPING_LAVA = m_8164984("dripping_lava", false);
    public static final SimpleParticleType f_6625501 = m_8164984("falling_lava", false);
    public static final SimpleParticleType f_1413568 = m_8164984("landing_lava", false);
    public static final SimpleParticleType DRIPPING_WATER = m_8164984("dripping_water", false);
    public static final SimpleParticleType f_8162066 = m_8164984("falling_water", false);
    public static final ParticleType<DustParticleOptions> DUST = m_0767510("dust", DustParticleOptions.DESERIALIZER);
    public static final SimpleParticleType EFFECT = m_8164984("effect", false);
    public static final SimpleParticleType ELDER_GUARDIAN = m_8164984("elder_guardian", true);
    public static final SimpleParticleType ENCHANTED_HIT = m_8164984("enchanted_hit", false);
    public static final SimpleParticleType ENCHANT = m_8164984("enchant", false);
    public static final SimpleParticleType END_ROD = m_8164984("end_rod", false);
    public static final SimpleParticleType ENTITY_EFFECT = m_8164984("entity_effect", false);
    public static final SimpleParticleType EXPLOSION_EMITTER = m_8164984("explosion_emitter", true);
    public static final SimpleParticleType EXPLOSION = m_8164984("explosion", true);
    public static final ParticleType<BlockParticleOptions> FALLING_DUST = m_0767510("falling_dust", BlockParticleOptions.DESERIALIZER);
    public static final SimpleParticleType FIREWORK = m_8164984("firework", false);
    public static final SimpleParticleType FISHING = m_8164984("fishing", false);
    public static final SimpleParticleType FLAME = m_8164984("flame", false);
    public static final SimpleParticleType f_7844762 = m_8164984("flash", false);
    public static final SimpleParticleType HAPPY_VILLAGER = m_8164984("happy_villager", false);
    public static final SimpleParticleType f_9081291 = m_8164984("composter", false);
    public static final SimpleParticleType HEART = m_8164984("heart", false);
    public static final SimpleParticleType INSTANT_EFFECT = m_8164984("instant_effect", false);
    public static final ParticleType<ItemParticleOptions> ITEM = m_0767510("item", ItemParticleOptions.DESERIALIZER);
    public static final SimpleParticleType ITEM_SLIME = m_8164984("item_slime", false);
    public static final SimpleParticleType ITEM_SNOWBALL = m_8164984("item_snowball", false);
    public static final SimpleParticleType LARGE_SMOKE = m_8164984("large_smoke", false);
    public static final SimpleParticleType LAVA = m_8164984("lava", false);
    public static final SimpleParticleType MYCELIUM = m_8164984("mycelium", false);
    public static final SimpleParticleType NOTE = m_8164984("note", false);
    public static final SimpleParticleType POOF = m_8164984("poof", true);
    public static final SimpleParticleType PORTAL = m_8164984("portal", false);
    public static final SimpleParticleType RAIN = m_8164984("rain", false);
    public static final SimpleParticleType SMOKE = m_8164984("smoke", false);
    public static final SimpleParticleType f_6323916 = m_8164984("sneeze", false);
    public static final SimpleParticleType SPIT = m_8164984("spit", true);
    public static final SimpleParticleType SQUID_INK = m_8164984("squid_ink", true);
    public static final SimpleParticleType SWEEP_ATTACK = m_8164984("sweep_attack", true);
    public static final SimpleParticleType TOTEM_OF_UNDYING = m_8164984("totem_of_undying", false);
    public static final SimpleParticleType SUSPENDED = m_8164984("underwater", false);
    public static final SimpleParticleType SPLASH = m_8164984("splash", false);
    public static final SimpleParticleType WITCH = m_8164984("witch", false);
    public static final SimpleParticleType BUBBLE_POP = m_8164984("bubble_pop", false);
    public static final SimpleParticleType CURRENT_DOWN = m_8164984("current_down", false);
    public static final SimpleParticleType BUBBLE_COLUMN_UP = m_8164984("bubble_column_up", false);
    public static final SimpleParticleType NAUTILUS = m_8164984("nautilus", false);
    public static final SimpleParticleType DOLPHIN = m_8164984("dolphin", false);
    public static final SimpleParticleType f_4350464 = m_8164984("campfire_cosy_smoke", true);
    public static final SimpleParticleType f_6390083 = m_8164984("campfire_signal_smoke", true);

    private static SimpleParticleType m_8164984(String string, boolean bl) {
        return Registry.register(Registry.PARTICLE_TYPE, string, new SimpleParticleType(bl));
    }

    private static <T extends ParticleOptions> ParticleType<T> m_0767510(String string, ParticleOptions.Deserializer<T> deserializer) {
        return Registry.register(Registry.PARTICLE_TYPE, string, new ParticleType<>(false, deserializer));
    }
}

