package net.minecraft.world.gen.structure.template;

import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public interface StructureProcessor {
    @Nullable
    StructureTemplate.StructureBlock process(BlockView blockView, BlockPos blockPos, StructureTemplate.StructureBlock structureBlock);
}

