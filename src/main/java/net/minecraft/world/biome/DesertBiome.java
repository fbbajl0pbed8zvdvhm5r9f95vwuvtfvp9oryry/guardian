package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DesertWellFeature;

public class DesertBiome extends Biome {
    public DesertBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.field_7204 = Blocks.field_7431;
        this.field_7206 = Blocks.field_7431;
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 2;
        this.biomeDecorator.sugarcanePerChunk = 50;
        this.biomeDecorator.cactusPerChunk = 10;
        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        if (var2.nextInt(1000) == 0) {
            int var5 = var3 + var2.nextInt(16) + 8;
            int var6 = var4 + var2.nextInt(16) + 8;
            DesertWellFeature var7 = new DesertWellFeature();
            var7.method_4028(var1, var2, var5, var1.getHighestBlockY(var5, var6) + 1, var6);
        }
    }
}

