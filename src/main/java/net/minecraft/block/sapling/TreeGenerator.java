package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public abstract class TreeGenerator {
    @Nullable
    protected abstract AbstractTreeFeature<FlowerConfiguration> pickTree(Random random);

    public boolean grow(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Random random) {
        AbstractTreeFeature<FlowerConfiguration> abstractTreeFeature = this.pickTree(random);
        if (abstractTreeFeature == null) {
            return false;
        }

        worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 4);
        if (abstractTreeFeature.place(
            worldAccess,
            (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)worldAccess.getChunkSource().getGenerator(),
            random,
            blockPos,
            Configuration.NONE
        )) {
            return true;
        }

        worldAccess.setBlockState(blockPos, blockState, 4);
        return false;
    }
}

