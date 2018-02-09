package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.ParentArea;

public interface DimensionOffset1Transformer extends DimensionTransformer {
    @Override
    default ParentArea transformParentArea(ParentArea parentArea) {
        return new ParentArea(parentArea.getX() - 1, parentArea.getZ() - 1, parentArea.getSizeX() + 2, parentArea.getSizeZ() + 2);
    }
}

