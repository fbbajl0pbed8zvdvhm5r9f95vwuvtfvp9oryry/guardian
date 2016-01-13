package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;

public class ShatteredSavannaBiome extends SavannaBiome {
    public ShatteredSavannaBiome(Biome.Settings settings) {
        super(settings);
        this.decorator.treeAttempts = 2;
        this.decorator.flowerAttempts = 2;
        this.decorator.grassAttempts = 5;
    }

    @Override
    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        this.surfaceBlock = Blocks.GRASS.defaultState();
        this.subsurfaceBlock = Blocks.DIRT.defaultState();
        if (d > 1.75) {
            this.surfaceBlock = Blocks.STONE.defaultState();
            this.subsurfaceBlock = Blocks.STONE.defaultState();
        } else if (d > -0.5) {
            this.surfaceBlock = Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.COARSE_DIRT);
        }

        this.buildSurfaces(world, random, blockStateStorage, i, j, d);
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        this.decorator.decorate(world, random, this, blockPos);
    }
}

