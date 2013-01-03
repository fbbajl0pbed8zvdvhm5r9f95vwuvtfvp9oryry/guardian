package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.VeinFeature;

public class ExtremeHillsBiome extends Biome {
    private Feature monsterEggVein = new VeinFeature(Block.MONSTER_EGG.id, 8);

    protected ExtremeHillsBiome(int var1) {
        super(var1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        int var5 = 3 + var2.nextInt(6);

        for (int var6 = 0; var6 < var5; var6++) {
            int var7 = var3 + var2.nextInt(16);
            int var8 = var2.nextInt(28) + 4;
            int var9 = var4 + var2.nextInt(16);
            int var10 = var1.getBlock(var7, var8, var9);
            if (var10 == Block.STONE.id) {
                var1.setBlockWithMetadata(var7, var8, var9, Block.EMERALD_ORE.id, 0, 4);
            }
        }

        for (int var11 = 0; var11 < 7; var11++) {
            int var12 = var3 + var2.nextInt(16);
            int var13 = var2.nextInt(64);
            int var14 = var4 + var2.nextInt(16);
            this.monsterEggVein.place(var1, var2, var12, var13, var14);
        }
    }
}

