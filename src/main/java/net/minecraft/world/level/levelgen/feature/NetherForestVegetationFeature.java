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

    /**
     * Places the given feature at the given location.
     * During world generation, features are provided with a 3x3 region of chunks, centered on the chunk being generated, that they can safely generate into.
     * 
     * @param context A context object with a reference to the level and the position the feature is being placed at
     */
    @Override
    public boolean place(FeaturePlaceContext<BlockPileConfiguration> context) {
        return place(context.level(), context.random(), context.origin(), context.config(), 8, 4);
    }

    public static boolean place(LevelAccessor level, Random random, BlockPos pos, BlockPileConfiguration config, int horizontalRadius, int verticalRadius) {
        BlockState blockState = level.getBlockState(pos.below());
        if (!blockState.is(BlockTags.NYLIUM)) {
            return false;
        }

        int i = pos.getY();
        if (i >= level.getMinBuildHeight() + 1 && i + 1 < level.getMaxBuildHeight()) {
            int j = 0;

            for (int k = 0; k < horizontalRadius * horizontalRadius; k++) {
                BlockPos blockPos = pos.offset(
                    random.nextInt(horizontalRadius) - random.nextInt(horizontalRadius),
                    random.nextInt(verticalRadius) - random.nextInt(verticalRadius),
                    random.nextInt(horizontalRadius) - random.nextInt(horizontalRadius)
                );
                BlockState blockState2 = config.stateProvider.getState(random, blockPos);
                if (level.isEmptyBlock(blockPos) && blockPos.getY() > level.getMinBuildHeight() && blockState2.canSurvive(level, blockPos)) {
                    level.setBlock(blockPos, blockState2, 2);
                    j++;
                }
            }

            return j > 0;
        } else {
            return false;
        }
    }
}

