package net.minecraft.world.biome.layer.traits;

import net.minecraft.world.biome.area.ParentArea;

public interface DimensionTransformer {
    ParentArea transformParentArea(ParentArea parentArea);
}

