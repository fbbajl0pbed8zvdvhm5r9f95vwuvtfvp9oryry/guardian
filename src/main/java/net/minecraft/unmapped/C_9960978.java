package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C1Transformer;

public enum C_9960978 implements C1Transformer {
    f_0602805;

    private static final int f_3723594 = Registry.BIOME.getId(Biomes.JUNGLE);
    private static final int f_8369040 = Registry.BIOME.getId(Biomes.f_7596779);

    @Override
    public int run(Context context, int i) {
        return context.nextInt(10) == 0 && i == f_3723594 ? f_8369040 : i;
    }
}

