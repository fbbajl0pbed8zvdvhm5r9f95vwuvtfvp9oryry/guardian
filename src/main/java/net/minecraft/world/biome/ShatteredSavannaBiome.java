package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;

public class ShatteredSavannaBiome extends MutatedBiome {
    public ShatteredSavannaBiome(int var1, Biome var2) {
        super(var1, var2);
        this.biomeDecorator.treesPerChunk = 2;
        this.biomeDecorator.flowersPerChunk = 2;
        this.biomeDecorator.grassPerChunk = 5;
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        this.field_7204 = Blocks.GRASS;
        this.field_7205 = 0;
        this.field_7206 = Blocks.DIRT;
        if (var7 > 1.75) {
            this.field_7204 = Blocks.STONE;
            this.field_7206 = Blocks.STONE;
        } else if (var7 > -0.5) {
            this.field_7204 = Blocks.DIRT;
            this.field_7205 = 1;
        }

        this.method_6426(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        this.biomeDecorator.method_3848(var1, var2, this, var3, var4);
    }
}

