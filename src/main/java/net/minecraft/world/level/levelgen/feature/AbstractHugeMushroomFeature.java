package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;

public abstract class AbstractHugeMushroomFeature extends Feature<HugeMushroomFeatureConfiguration> {
    public AbstractHugeMushroomFeature(Codec<HugeMushroomFeatureConfiguration> codec) {
        super(codec);
    }

    protected void placeTrunk(
        LevelAccessor level, Random random, BlockPos pos, HugeMushroomFeatureConfiguration config, int maxHeight, BlockPos.MutableBlockPos mutablePos
    ) {
        for (int i = 0; i < maxHeight; i++) {
            mutablePos.set(pos).move(Direction.UP, i);
            if (!level.getBlockState(mutablePos).isSolidRender(level, mutablePos)) {
                this.setBlock(level, mutablePos, config.stemProvider.getState(random, pos));
            }
        }
    }

    protected int getTreeHeight(Random random) {
        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }

        return i;
    }

    protected boolean isValidPosition(
        LevelAccessor level, BlockPos pos, int maxHeight, BlockPos.MutableBlockPos mutablePos, HugeMushroomFeatureConfiguration config
    ) {
        int i = pos.getY();
        if (i >= 1 && i + maxHeight + 1 < 256) {
            Block block = level.getBlockState(pos.below()).getBlock();
            if (!isDirt(block) && !block.is(BlockTags.MUSHROOM_GROW_BLOCK)) {
                return false;
            }

            for (int j = 0; j <= maxHeight; j++) {
                int k = this.getTreeRadiusForHeight(-1, -1, config.foliageRadius, j);

                for (int l = -k; l <= k; l++) {
                    for (int m = -k; m <= k; m++) {
                        BlockState blockState = level.getBlockState(mutablePos.setWithOffset(pos, l, j, m));
                        if (!blockState.isAir() && !blockState.is(BlockTags.LEAVES)) {
                            return false;
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean place(
        WorldGenLevel worldGenLevel,
        ChunkGenerator chunkGenerator,
        Random random,
        BlockPos blockPos,
        HugeMushroomFeatureConfiguration hugeMushroomFeatureConfiguration
    ) {
        int i = this.getTreeHeight(random);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        if (!this.isValidPosition(worldGenLevel, blockPos, i, mutableBlockPos, hugeMushroomFeatureConfiguration)) {
            return false;
        }

        this.makeCap(worldGenLevel, random, blockPos, i, mutableBlockPos, hugeMushroomFeatureConfiguration);
        this.placeTrunk(worldGenLevel, random, blockPos, hugeMushroomFeatureConfiguration, i, mutableBlockPos);
        return true;
    }

    protected abstract int getTreeRadiusForHeight(int i, int j, int foliageRadius, int y);

    protected abstract void makeCap(
        LevelAccessor level, Random random, BlockPos pos, int treeHeight, BlockPos.MutableBlockPos mutablePos, HugeMushroomFeatureConfiguration config
    );
}

