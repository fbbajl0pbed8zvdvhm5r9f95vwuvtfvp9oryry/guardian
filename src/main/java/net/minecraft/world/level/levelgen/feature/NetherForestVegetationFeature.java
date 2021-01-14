package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;

public class NetherForestVegetationFeature extends Feature<BlockPileConfiguration> {
    public NetherForestVegetationFeature(Codec<BlockPileConfiguration> codec) {
        super(codec);
    }

    public boolean place(
        WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, BlockPileConfiguration blockPileConfiguration
    ) {
        return place(worldGenLevel, random, blockPos, blockPileConfiguration, 8, 4);
    }

    public static boolean place(LevelAccessor level, Random random, BlockPos pos, BlockPileConfiguration config, int horizontalRadius, int verticalRadius) {
        Block block = level.getBlockState(pos.below()).getBlock();
        if (!block.is(BlockTags.NYLIUM)) {
            return false;
        }

        int i = pos.getY();
        if (i >= 1 && i + 1 < 256) {
            int j = 0;

            for (int k = 0; k < horizontalRadius * horizontalRadius; k++) {
                BlockPos blockPos = pos.offset(
                    random.nextInt(horizontalRadius) - random.nextInt(horizontalRadius),
                    random.nextInt(verticalRadius) - random.nextInt(verticalRadius),
                    random.nextInt(horizontalRadius) - random.nextInt(horizontalRadius)
                );
                BlockState blockState = config.stateProvider.getState(random, blockPos);
                if (level.isEmptyBlock(blockPos) && blockPos.getY() > 0 && blockState.canSurvive(level, blockPos)) {
                    level.setBlock(blockPos, blockState, 2);
                    j++;
                }
            }

            return j > 0;
        } else {
            return false;
        }
    }
}

