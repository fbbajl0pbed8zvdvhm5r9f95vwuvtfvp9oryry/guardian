package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;

public class ForestRockFeature extends Feature<SingleStateFeatureConfig> {
    public ForestRockFeature(Codec<SingleStateFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<SingleStateFeatureConfig> lvt1) {
        BlockPos blockPos = lvt1.method_33655();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        Random random = lvt1.method_33654();
        SingleStateFeatureConfig singleStateFeatureConfig = lvt1.method_33656();

        while (blockPos.getY() > structureWorldAccess.getBottomSectionLimit() + 3) {
            if (!structureWorldAccess.isAir(blockPos.down())) {
                BlockState blockState = structureWorldAccess.getBlockState(blockPos.down());
                if (isSoil(blockState) || isStone(blockState)) {
                    break;
                }
            }

            blockPos = blockPos.down();
        }

        if (blockPos.getY() <= structureWorldAccess.getBottomSectionLimit() + 3) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            int j = random.nextInt(2);
            int k = random.nextInt(2);
            int l = random.nextInt(2);
            float f = (j + k + l) * 0.333F + 0.5F;

            for (BlockPos blockPos2 : BlockPos.iterate(blockPos.add(-j, -k, -l), blockPos.add(j, k, l))) {
                if (blockPos2.getSquaredDistance(blockPos) <= f * f) {
                    structureWorldAccess.setBlockState(blockPos2, singleStateFeatureConfig.state, 4);
                }
            }

            blockPos = blockPos.add(-1 + random.nextInt(2), -random.nextInt(2), -1 + random.nextInt(2));
        }

        return true;
    }
}

