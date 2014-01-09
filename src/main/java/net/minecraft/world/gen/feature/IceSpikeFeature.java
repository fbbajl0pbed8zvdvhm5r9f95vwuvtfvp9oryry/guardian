package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class IceSpikeFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var1.isAir(var3) && var3.getY() > 2) {
            var3 = var3.down();
        }

        if (var1.getBlock(var3) != Blocks.SNOW) {
            return false;
        }

        var3 = var3.up(var2.nextInt(4));
        int var4 = var2.nextInt(4) + 7;
        int var5 = var4 / 4 + var2.nextInt(2);
        if (var5 > 1 && var2.nextInt(60) == 0) {
            var3 = var3.up(10 + var2.nextInt(30));
        }

        for (int var6 = 0; var6 < var4; var6++) {
            float var7 = (1.0F - (float)var6 / var4) * var5;
            int var8 = MathHelper.ceil(var7);

            for (int var9 = -var8; var9 <= var8; var9++) {
                float var10 = MathHelper.abs(var9) - 0.25F;

                for (int var11 = -var8; var11 <= var8; var11++) {
                    float var12 = MathHelper.abs(var11) - 0.25F;
                    if ((var9 == 0 && var11 == 0 || !(var10 * var10 + var12 * var12 > var7 * var7))
                        && (var9 != -var8 && var9 != var8 && var11 != -var8 && var11 != var8 || !(var2.nextFloat() > 0.75F))) {
                        Block var13 = var1.getBlock(new BlockPos(var3.getX() + var9, var3.getY() + var6, var3.getZ() + var11));
                        if (var13.getMaterial() == Material.AIR || var13 == Blocks.DIRT || var13 == Blocks.SNOW || var13 == Blocks.ICE) {
                            this.setBlock(var1, new BlockPos(var3.getX() + var9, var3.getY() + var6, var3.getZ() + var11), Blocks.PACKED_ICE);
                        }

                        if (var6 != 0 && var8 > 1) {
                            var13 = var1.getBlock(new BlockPos(var3.getX() + var9, var3.getY() - var6, var3.getZ() + var11));
                            if (var13.getMaterial() == Material.AIR || var13 == Blocks.DIRT || var13 == Blocks.SNOW || var13 == Blocks.ICE) {
                                this.setBlock(var1, new BlockPos(var3.getX() + var9, var3.getY() - var6, var3.getZ() + var11), Blocks.PACKED_ICE);
                            }
                        }
                    }
                }
            }
        }

        int var15 = var5 - 1;
        if (var15 < 0) {
            var15 = 0;
        } else if (var15 > 1) {
            var15 = 1;
        }

        for (int var16 = -var15; var16 <= var15; var16++) {
            for (int var17 = -var15; var17 <= var15; var17++) {
                int var18 = var3.getY() - 1;
                int var19 = 50;
                if (Math.abs(var16) == 1 && Math.abs(var17) == 1) {
                    var19 = var2.nextInt(5);
                }

                while (var18 > 50) {
                    Block var20 = var1.getBlock(new BlockPos(var3.getX() + var16, var18, var3.getZ() + var17));
                    if (var20.getMaterial() != Material.AIR
                        && var20 != Blocks.DIRT
                        && var20 != Blocks.SNOW
                        && var20 != Blocks.ICE
                        && var20 != Blocks.PACKED_ICE) {
                        break;
                    }

                    this.setBlock(var1, new BlockPos(var3.getX() + var16, var18, var3.getZ() + var17), Blocks.PACKED_ICE);
                    var18--;
                    if (--var19 <= 0) {
                        var18 -= var2.nextInt(5) + 1;
                        var19 = var2.nextInt(5);
                    }
                }
            }
        }

        return true;
    }
}

