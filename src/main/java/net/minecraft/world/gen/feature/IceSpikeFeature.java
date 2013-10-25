package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class IceSpikeFeature extends Feature {
    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        while (var1.isAir(var3, var4, var5) && var4 > 2) {
            var4--;
        }

        if (var1.getBlock(var3, var4, var5) != Blocks.SNOW) {
            return false;
        }

        var4 += var2.nextInt(4);
        int var6 = var2.nextInt(4) + 7;
        int var7 = var6 / 4 + var2.nextInt(2);
        if (var7 > 1 && var2.nextInt(60) == 0) {
            var4 += 10 + var2.nextInt(30);
        }

        for (int var8 = 0; var8 < var6; var8++) {
            float var9 = (1.0F - (float)var8 / var6) * var7;
            int var10 = MathHelper.ceil(var9);

            for (int var11 = -var10; var11 <= var10; var11++) {
                float var12 = MathHelper.abs(var11) - 0.25F;

                for (int var13 = -var10; var13 <= var10; var13++) {
                    float var14 = MathHelper.abs(var13) - 0.25F;
                    if ((var11 == 0 && var13 == 0 || !(var12 * var12 + var14 * var14 > var9 * var9))
                        && (var11 != -var10 && var11 != var10 && var13 != -var10 && var13 != var10 || !(var2.nextFloat() > 0.75F))) {
                        Block var15 = var1.getBlock(var3 + var11, var4 + var8, var5 + var13);
                        if (var15.getMaterial() == Material.AIR || var15 == Blocks.DIRT || var15 == Blocks.SNOW || var15 == Blocks.ICE) {
                            this.method_4026(var1, var3 + var11, var4 + var8, var5 + var13, Blocks.PACKED_ICE);
                        }

                        if (var8 != 0 && var10 > 1) {
                            var15 = var1.getBlock(var3 + var11, var4 - var8, var5 + var13);
                            if (var15.getMaterial() == Material.AIR || var15 == Blocks.DIRT || var15 == Blocks.SNOW || var15 == Blocks.ICE) {
                                this.method_4026(var1, var3 + var11, var4 - var8, var5 + var13, Blocks.PACKED_ICE);
                            }
                        }
                    }
                }
            }
        }

        int var17 = var7 - 1;
        if (var17 < 0) {
            var17 = 0;
        } else if (var17 > 1) {
            var17 = 1;
        }

        for (int var18 = -var17; var18 <= var17; var18++) {
            for (int var19 = -var17; var19 <= var17; var19++) {
                int var20 = var4 - 1;
                int var21 = 50;
                if (Math.abs(var18) == 1 && Math.abs(var19) == 1) {
                    var21 = var2.nextInt(5);
                }

                while (var20 > 50) {
                    Block var22 = var1.getBlock(var3 + var18, var20, var5 + var19);
                    if (var22.getMaterial() != Material.AIR
                        && var22 != Blocks.DIRT
                        && var22 != Blocks.SNOW
                        && var22 != Blocks.ICE
                        && var22 != Blocks.PACKED_ICE) {
                        break;
                    }

                    this.method_4026(var1, var3 + var18, var20, var5 + var19, Blocks.PACKED_ICE);
                    var20--;
                    if (--var21 <= 0) {
                        var20 -= var2.nextInt(5) + 1;
                        var21 = var2.nextInt(5);
                    }
                }
            }
        }

        return true;
    }
}

