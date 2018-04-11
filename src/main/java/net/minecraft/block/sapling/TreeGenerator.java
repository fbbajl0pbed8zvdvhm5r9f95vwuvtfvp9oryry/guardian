package net.minecraft.block.sapling;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FeatureConfiguration;

public abstract class TreeGenerator {
    @Nullable
    protected abstract AbstractTreeFeature<FeatureConfiguration> pickTree(Random random);

    public boolean grow(World world, BlockPos blockPos, BlockState blockState, Random random) {
        AbstractTreeFeature<FeatureConfiguration> abstractTreeFeature = this.pickTree(random);
        if (abstractTreeFeature == null) {
            return false;
        }

        world.setBlockState(blockPos, Blocks.AIR.defaultState(), 4);
        if (abstractTreeFeature.place(
            world, (ChunkGenerator<? extends ChunkGeneratorSettings>)world.getChunkSource().getGenerator(), random, blockPos, Configuration.NONE
        )) {
            return true;
        }

        world.setBlockState(blockPos, blockState, 4);
        return false;
    }
}

