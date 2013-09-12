package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;

public class BlockVeinFeature extends Feature {
    private Block block;
    private int size;

    public BlockVeinFeature(Block var1, int var2) {
        super(false);
        this.block = var1;
        this.size = var2;
    }

    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        while (var4 > 3) {
            if (!var1.isAir(var3, var4 - 1, var5)) {
                Block var6 = var1.getBlock(var3, var4 - 1, var5);
                if (var6 == Blocks.GRASS || var6 == Blocks.DIRT || var6 == Blocks.STONE) {
                    break;
                }
            }

            var4--;
        }

        if (var4 <= 3) {
            return false;
        }

        int var18 = this.size;

        for (int var7 = 0; var18 >= 0 && var7 < 3; var7++) {
            int var8 = var18 + var2.nextInt(2);
            int var9 = var18 + var2.nextInt(2);
            int var10 = var18 + var2.nextInt(2);
            float var11 = (var8 + var9 + var10) * 0.333F + 0.5F;

            for (int var12 = var3 - var8; var12 <= var3 + var8; var12++) {
                for (int var13 = var5 - var10; var13 <= var5 + var10; var13++) {
                    for (int var14 = var4 - var9; var14 <= var4 + var9; var14++) {
                        float var15 = var12 - var3;
                        float var16 = var13 - var5;
                        float var17 = var14 - var4;
                        if (!(var15 * var15 + var16 * var16 + var17 * var17 > var11 * var11)) {
                            var1.setBlockWithMetadata(var12, var14, var13, this.block, 0, 4);
                        }
                    }
                }
            }

            var3 += -(var18 + 1) + var2.nextInt(2 + var18 * 2);
            var5 += -(var18 + 1) + var2.nextInt(2 + var18 * 2);
            var4 += 0 - var2.nextInt(2);
        }

        return true;
    }
}

