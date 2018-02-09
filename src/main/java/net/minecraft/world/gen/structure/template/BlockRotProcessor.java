package net.minecraft.world.gen.structure.template;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public class BlockRotProcessor implements StructureProcessor {
    private final float integrity;
    private final Random random;

    public BlockRotProcessor(BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        this.integrity = structurePlaceSettings.getIntegrity();
        this.random = structurePlaceSettings.getRandom(blockPos);
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlock process(WorldAccess worldAccess, BlockPos blockPos, StructureTemplate.StructureBlock structureBlock) {
        return !(this.integrity >= 1.0F) && !(this.random.nextFloat() <= this.integrity) ? null : structureBlock;
    }
}

