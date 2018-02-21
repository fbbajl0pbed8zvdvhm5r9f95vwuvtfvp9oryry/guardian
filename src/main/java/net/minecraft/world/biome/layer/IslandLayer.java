package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer0;

public enum IslandLayer implements AreaTransformer0 {
    INSTANCE;

    @Override
    public int applyPixel(Context context, ParentArea parentArea, int i, int j) {
        if (i == -parentArea.getX()
            && j == -parentArea.getZ()
            && parentArea.getX() > -parentArea.getSizeX()
            && parentArea.getX() <= 0
            && parentArea.getZ() > -parentArea.getSizeZ()
            && parentArea.getZ() <= 0) {
            return 1;
        } else {
            return context.nextInt(10) == 0 ? 1 : Layers.OCEAN;
        }
    }
}

