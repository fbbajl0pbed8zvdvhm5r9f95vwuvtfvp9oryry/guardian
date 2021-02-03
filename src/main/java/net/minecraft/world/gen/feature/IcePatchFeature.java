package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public class IcePatchFeature extends DiskFeature {
    public IcePatchFeature(Codec<DiskFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<DiskFeatureConfig> lvt1) {
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        ChunkGenerator chunkGenerator = lvt1.method_33653();
        Random random = lvt1.method_33654();
        DiskFeatureConfig diskFeatureConfig = lvt1.method_33656();
        BlockPos blockPos = lvt1.method_33655();

        while (structureWorldAccess.isAir(blockPos) && blockPos.getY() > structureWorldAccess.getBottomSectionLimit() + 2) {
            blockPos = blockPos.down();
        }

        return !structureWorldAccess.getBlockState(blockPos).isOf(Blocks.SNOW_BLOCK)
            ? false
            : super.generate(new class_5821<>(structureWorldAccess, chunkGenerator, random, blockPos, diskFeatureConfig));
    }
}

