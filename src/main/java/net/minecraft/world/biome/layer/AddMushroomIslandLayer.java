package net.minecraft.world.biome.layer;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.BishopTransformer;

public enum AddMushroomIslandLayer implements BishopTransformer {
    INSTANCE;

    private static final int MUSHROOM_ISLAND = Registry.BIOME.getId(Biomes.MUSHROOM_ISLAND);

    @Override
    public int apply(Context context, int i, int j, int k, int l, int m) {
        return Layers.isShallowOcean(m)
                && Layers.isShallowOcean(l)
                && Layers.isShallowOcean(i)
                && Layers.isShallowOcean(k)
                && Layers.isShallowOcean(j)
                && context.nextInt(100) == 0
            ? MUSHROOM_ISLAND
            : m;
    }
}

