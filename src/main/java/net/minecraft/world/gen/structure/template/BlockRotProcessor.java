package net.minecraft.world.gen.structure.template;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class BlockRotProcessor implements StructureProcessor {
    final float integrity;

    public BlockRotProcessor(float f) {
        this.integrity = f;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlock process(
        WorldView worldView,
        BlockPos blockPos,
        StructureTemplate.StructureBlock structureBlock,
        StructureTemplate.StructureBlock structureBlock2,
        StructurePlaceSettings structurePlaceSettings
    ) {
        Random random = structurePlaceSettings.getRandom(blockPos);
        return !(this.integrity >= 1.0F) && !(random.nextFloat() <= this.integrity) ? null : structureBlock2;
    }
}

