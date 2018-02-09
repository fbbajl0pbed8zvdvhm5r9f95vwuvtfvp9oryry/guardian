package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.ParentArea;

public interface DimensionOffset0Transformer extends DimensionTransformer {
    @Override
    default ParentArea transformParentArea(ParentArea parentArea) {
        return parentArea;
    }
}

