package net.minecraft.world.biome.layer;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.C1Transformer;

public enum AddSunflowerPlainsLayer implements C1Transformer {
    INSTANCE;

    private static final int PLAINS = Registry.BIOME.getId(Biomes.PLAINS);
    private static final int MUTATED_PLAINS = Registry.BIOME.getId(Biomes.MUTATED_PLAINS);

    @Override
    public int run(Context context, int i) {
        return context.nextInt(57) == 0 && i == PLAINS ? MUTATED_PLAINS : i;
    }
}

