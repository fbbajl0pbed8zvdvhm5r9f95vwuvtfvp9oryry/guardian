package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;

public class NetherForestVegetationFeature extends Feature<BlockPileConfiguration> {
    public NetherForestVegetationFeature(Codec<BlockPileConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockPileConfiguration> featurePlaceContext) {
        return place(featurePlaceContext.level(), featurePlaceContext.random(), featurePlaceContext.origin(), featurePlaceContext.config(), 8, 4);
    }

    public static boolean place(LevelAccessor level, Random random, BlockPos pos, BlockPileConfiguration config, int i, int j) {
        BlockState blockState = level.getBlockState(pos.below());
        if (!blockState.is(BlockTags.NYLIUM)) {
            return false;
        }

        int k = pos.getY();
        if (k >= level.getMinBuildHeight() + 1 && k + 1 < level.getMaxBuildHeight()) {
            int l = 0;

            for (int m = 0; m < i * i; m++) {
                BlockPos blockPos = pos.offset(
                    random.nextInt(i) - random.nextInt(i), random.nextInt(j) - random.nextInt(j), random.nextInt(i) - random.nextInt(i)
                );
                BlockState blockState2 = config.stateProvider.getState(random, blockPos);
                if (level.isEmptyBlock(blockPos) && blockPos.getY() > level.getMinBuildHeight() && blockState2.canSurvive(level, blockPos)) {
                    level.setBlock(blockPos, blockState2, 2);
                    l++;
                }
            }

            return l > 0;
        } else {
            return false;
        }
    }
}

