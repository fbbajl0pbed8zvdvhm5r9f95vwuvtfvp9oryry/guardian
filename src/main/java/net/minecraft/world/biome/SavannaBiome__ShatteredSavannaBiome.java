package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SavannaBiome__ShatteredSavannaBiome extends MutatedBiome {
    public SavannaBiome__ShatteredSavannaBiome(int var1, Biome var2) {
        super(var1, var2);
        this.decorator.treeAttempts = 2;
        this.decorator.flowerAttempts = 2;
        this.decorator.grassAttempts = 5;
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        this.surfaceBlock = Blocks.GRASS;
        this.surfaceBlockMetadata = 0;
        this.subsurfaceBlock = Blocks.DIRT;
        if (var7 > 1.75) {
            this.surfaceBlock = Blocks.STONE;
            this.subsurfaceBlock = Blocks.STONE;
        } else if (var7 > -0.5) {
            this.surfaceBlock = Blocks.DIRT;
            this.surfaceBlockMetadata = DirtBlock__Variant.DOARSE_DIRT.getId();
        }

        this.buildSurfaces(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        this.decorator.decorate(var1, var2, this, var3);
    }
}

