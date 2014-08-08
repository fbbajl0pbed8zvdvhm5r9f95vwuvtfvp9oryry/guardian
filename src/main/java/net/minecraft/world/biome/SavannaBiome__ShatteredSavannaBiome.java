package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;

public class SavannaBiome__ShatteredSavannaBiome extends MutatedBiome {
    public SavannaBiome__ShatteredSavannaBiome(int var1, Biome var2) {
        super(var1, var2);
        this.decorator.treeAttempts = 2;
        this.decorator.flowerAttempts = 2;
        this.decorator.grassAttempts = 5;
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, BlockStateStorage var3, int var4, int var5, double var6) {
        this.surfaceBlock = Blocks.GRASS.defaultState();
        this.subsurfaceBlock = Blocks.DIRT.defaultState();
        if (var6 > 1.75) {
            this.surfaceBlock = Blocks.STONE.defaultState();
            this.subsurfaceBlock = Blocks.STONE.defaultState();
        } else if (var6 > -0.5) {
            this.surfaceBlock = Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.COARSE_DIRT);
        }

        this.buildSurfaces(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        this.decorator.decorate(var1, var2, this, var3);
    }
}

