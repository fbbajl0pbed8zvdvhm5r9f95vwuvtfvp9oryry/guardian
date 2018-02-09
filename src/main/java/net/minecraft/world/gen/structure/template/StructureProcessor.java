package net.minecraft.world.gen.structure.template;

import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public interface StructureProcessor {
    @Nullable
    StructureTemplate.StructureBlock process(WorldAccess worldAccess, BlockPos blockPos, StructureTemplate.StructureBlock structureBlock);
}

