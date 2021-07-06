package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public abstract class AbstractFlowerFeature<U extends FeatureConfiguration> extends Feature<U> {
    public AbstractFlowerFeature(Codec<U> codec) {
        super(codec);
    }

    /**
     * Places the given feature at the given location.
     * During world generation, features are provided with a 3x3 region of chunks, centered on the chunk being generated, that they can safely generate into.
     * 
     * @param context A context object with a reference to the level and the position the feature is being placed at
     */
    @Override
    public boolean place(FeaturePlaceContext<U> context) {
        Random random = context.random();
        BlockPos blockPos = context.origin();
        WorldGenLevel worldGenLevel = context.level();
        U featureConfiguration = context.config();
        BlockState blockState = this.getRandomFlower(random, blockPos, featureConfiguration);
        int i = 0;

        for (int j = 0; j < this.getCount(featureConfiguration); j++) {
            BlockPos blockPos2 = this.getPos(random, blockPos, featureConfiguration);
            if (worldGenLevel.isEmptyBlock(blockPos2)
                && blockState.canSurvive(worldGenLevel, blockPos2)
                && this.isValid(worldGenLevel, blockPos2, featureConfiguration)) {
                worldGenLevel.setBlock(blockPos2, blockState, 2);
                i++;
            }
        }

        return i > 0;
    }

    public abstract boolean isValid(LevelAccessor level, BlockPos pos, U config);

    public abstract int getCount(U config);

    public abstract BlockPos getPos(Random random, BlockPos pos, U config);

    public abstract BlockState getRandomFlower(Random random, BlockPos pos, U config);
}

