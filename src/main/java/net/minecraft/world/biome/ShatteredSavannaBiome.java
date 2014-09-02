package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2180;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

public class ShatteredSavannaBiome extends MutatedBiome {
    public ShatteredSavannaBiome(int var1, Biome var2) {
        super(var1, var2);
        this.biomeDecorator.treesPerChunk = 2;
        this.biomeDecorator.flowersPerChunk = 2;
        this.biomeDecorator.grassPerChunk = 5;
    }

    @Override
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        this.topBlock = Blocks.GRASS.getDefaultState();
        this.baseBlock = Blocks.DIRT.getDefaultState();
        if (var6 > 1.75) {
            this.topBlock = Blocks.STONE.getDefaultState();
            this.baseBlock = Blocks.STONE.getDefaultState();
        } else if (var6 > -0.5) {
            this.topBlock = Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.COARSE_DIRT);
        }

        this.method_8590(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        this.biomeDecorator.decorate(var1, var2, this, var3);
    }
}

