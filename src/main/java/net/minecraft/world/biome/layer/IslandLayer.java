package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer0;

public enum IslandLayer implements AreaTransformer0 {
    INSTANCE;

    @Override
    public int applyPixel(Context context, int i, int j) {
        if (i == 0 && j == 0) {
            return 1;
        } else {
            return context.nextInt(10) == 0 ? 1 : Layers.OCEAN;
        }
    }
}

