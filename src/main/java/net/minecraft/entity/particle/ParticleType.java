package net.minecraft.entity.particle;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;

public class ParticleType<T extends ParticleOptions> {
    public static final IdRegistry<Identifier, ParticleType<? extends ParticleOptions>> BY_ID = new IdRegistry<>();
    private static int f_29475527;
    private final Identifier key;
    private final int parameterCount;
    private final boolean ignoreDistance;
    private final ParticleOptions.Deserializer<T> deserializer;

    protected ParticleType(Identifier identifier, int i, boolean bl, ParticleOptions.Deserializer<T> deserializer) {
        this.key = identifier;
        this.parameterCount = i;
        this.ignoreDistance = bl;
        this.deserializer = deserializer;
    }

    public static void init() {
        register("ambient_entity_effect", false);
        register("angry_villager", false);
        register("barrier", false);
        register("block", false, BlockParticleOptions.DESERIALIZER);
        register("bubble", false);
        register("cloud", false);
        register("crit", false);
        register("damage_indicator", true);
        register("dragon_breath", false);
        register("dripping_lava", false);
        register("dripping_water", false);
        register("dust", false, DustParticleOptions.DESERIALIZER);
        register("effect", false);
        register("elder_guardian", true);
        register("enchanted_hit", false);
        register("enchant", false);
        register("end_rod", false);
        register("entity_effect", false);
        register("explosion_emitter", true);
        register("explosion", true);
        register("falling_dust", false, BlockParticleOptions.DESERIALIZER);
        register("firework", false);
        register("fishing", false);
        register("flame", false);
        register("happy_villager", false);
        register("heart", false);
        register("instant_effect", false);
        register("item", false, ItemParticleOptions.DESERIALIZER);
        register("item_slime", false);
        register("item_snowball", false);
        register("large_smoke", false);
        register("lava", false);
        register("mycelium", false);
        register("note", false);
        register("poof", true);
        register("portal", false);
        register("rain", false);
        register("smoke", false);
        register("spit", true);
        register("squid_ink", true);
        register("sweep_attack", true);
        register("totem_of_undying", false);
        register("underwater", false);
        register("splash", false);
        register("witch", false);
        register("bubble_pop", false);
        register("current_down", false);
        register("bubble_column_up", false);
        register("nautilus", false);
        register("dolphin", false);
    }

    public Identifier getKey() {
        return this.key;
    }

    public int getParameterCount() {
        return this.parameterCount;
    }

    public boolean ignoreDistance() {
        return this.ignoreDistance;
    }

    public ParticleOptions.Deserializer<T> getDeserializer() {
        return this.deserializer;
    }

    private static void register(String string, boolean bl) {
        int i = f_29475527++;
        BY_ID.register(i, new Identifier(string), new SimpleParticleType(new Identifier(string), i, bl));
    }

    private static <T extends ParticleOptions> void register(String string, boolean bl, ParticleOptions.Deserializer<T> deserializer) {
        int i = f_29475527++;
        BY_ID.register(i, new Identifier(string), new ParticleType<>(new Identifier(string), i, bl, deserializer));
    }
}

