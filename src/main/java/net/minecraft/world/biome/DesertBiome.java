package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DesertWellFeature;

public class DesertBiome extends Biome {
    public DesertBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.topBlock = Blocks.SAND.getDefaultState();
        this.baseBlock = Blocks.SAND.getDefaultState();
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 2;
        this.biomeDecorator.sugarcanePerChunk = 50;
        this.biomeDecorator.cactusPerChunk = 10;
        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        super.decorate(var1, var2, var3);
        if (var2.nextInt(1000) == 0) {
            int var4 = var2.nextInt(16) + 8;
            int var5 = var2.nextInt(16) + 8;
            BlockPos var6 = var1.getHighestBlock(var3.add(var4, 0, var5)).up();
            new DesertWellFeature().generate(var1, var2, var6);
        }
    }
}

