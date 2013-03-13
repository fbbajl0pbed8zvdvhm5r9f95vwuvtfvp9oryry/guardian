package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.world.World;

public class FillerBlockFeature extends Feature {
    private int field_4896;

    public FillerBlockFeature(int var1) {
        this.field_4896 = var1;
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        if (var1.isAir(var3, var4, var5) && var1.getBlock(var3, var4 - 1, var5) == this.field_4896) {
            int var6 = var2.nextInt(32) + 6;
            int var7 = var2.nextInt(4) + 1;

            for (int var8 = var3 - var7; var8 <= var3 + var7; var8++) {
                for (int var9 = var5 - var7; var9 <= var5 + var7; var9++) {
                    int var10 = var8 - var3;
                    int var11 = var9 - var5;
                    if (var10 * var10 + var11 * var11 <= var7 * var7 + 1 && var1.getBlock(var8, var4 - 1, var9) != this.field_4896) {
                        return false;
                    }
                }
            }

            for (int var13 = var4; var13 < var4 + var6 && var13 < 128; var13++) {
                for (int var15 = var3 - var7; var15 <= var3 + var7; var15++) {
                    for (int var16 = var5 - var7; var16 <= var5 + var7; var16++) {
                        int var17 = var15 - var3;
                        int var12 = var16 - var5;
                        if (var17 * var17 + var12 * var12 <= var7 * var7 + 1) {
                            var1.method_4721(var15, var13, var16, Block.OBSIDIAN.id, 0, 2);
                        }
                    }
                }
            }

            EndCrystalEntity var14 = new EndCrystalEntity(var1);
            var14.refreshPositionAndAngles(var3 + 0.5F, var4 + var6, var5 + 0.5F, var2.nextFloat() * 360.0F, 0.0F);
            var1.spawnEntity(var14);
            var1.method_4721(var3, var4 + var6, var5, Block.BEDROCK.id, 0, 2);
            return true;
        } else {
            return false;
        }
    }
}

