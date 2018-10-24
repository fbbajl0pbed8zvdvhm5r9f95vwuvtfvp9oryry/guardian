package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C1Transformer;

public enum C_92373960 implements C1Transformer {
    INSTANCE;

    private static final int f_81336208 = Registry.BIOME.getId(Biomes.JUNGLE);
    private static final int f_59645435 = Registry.BIOME.getId(Biomes.BAMBOO_JUNGLE);

    @Override
    public int run(Context context, int i) {
        return context.nextInt(10) == 0 && i == f_81336208 ? f_59645435 : i;
    }
}

