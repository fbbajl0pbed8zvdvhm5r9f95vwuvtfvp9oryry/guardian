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
        register("explode", true);
        register("largeexplode", true);
        register("hugeexplosion", true);
        register("fireworksSpark", false);
        register("bubble", false);
        register("splash", false);
        register("wake", false);
        register("suspended", false);
        register("depthsuspend", false);
        register("crit", false);
        register("magicCrit", false);
        register("smoke", false);
        register("largesmoke", false);
        register("spell", false);
        register("instantSpell", false);
        register("mobSpell", false);
        register("mobSpellAmbient", false);
        register("witchMagic", false);
        register("dripWater", false);
        register("dripLava", false);
        register("angryVillager", false);
        register("happyVillager", false);
        register("townaura", false);
        register("note", false);
        register("portal", false);
        register("enchantmenttable", false);
        register("flame", false);
        register("lava", false);
        register("footstep", false);
        register("cloud", false);
        register("reddust", false);
        register("snowballpoof", false);
        register("snowshovel", false);
        register("slime", false);
        register("heart", false);
        register("barrier", false);
        register("iconcrack", false, ItemParticleOptions.DESERIALIZER);
        register("blockcrack", false, BlockParticleOptions.DESERIALIZER);
        register("blockdust", false, BlockParticleOptions.DESERIALIZER);
        register("droplet", false);
        register("take", false);
        register("mobappearance", true);
        register("dragonbreath", false);
        register("endRod", false);
        register("damageIndicator", true);
        register("sweepAttack", true);
        register("fallingdust", false, BlockParticleOptions.DESERIALIZER);
        register("totem", false);
        register("spit", true);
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

    private static void register(String string, boolean bl, ParticleOptions.Deserializer<? extends ParticleOptions> deserializer) {
        int i = f_29475527++;
        BY_ID.register(i, new Identifier(string), new ParticleType<>(new Identifier(string), i, bl, deserializer));
    }
}

