package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DesertWellFeature;

public class DesertBiome extends Biome {
    public DesertBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
        this.surfaceBlock = Blocks.SAND;
        this.subsurfaceBlock = Blocks.SAND;
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 2;
        this.decorator.sugarcaneAttempts = 50;
        this.decorator.cactusAttempts = 10;
        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        if (var2.nextInt(1000) == 0) {
            int var5 = var3 + var2.nextInt(16) + 8;
            int var6 = var4 + var2.nextInt(16) + 8;
            DesertWellFeature var7 = new DesertWellFeature();
            var7.place(var1, var2, var5, var1.getHeight(var5, var6) + 1, var6);
        }
    }
}

