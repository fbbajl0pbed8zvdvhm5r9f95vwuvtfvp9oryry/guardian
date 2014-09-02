package net.minecraft;

import java.util.BitSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
class class_2434 {
    private final float[] field_10879;
    private final int[] field_10880;

    public class_2434(BlockModelRenderer var1) {
        this.field_10878 = var1;
        this.field_10879 = new float[4];
        this.field_10880 = new int[4];
    }

    public void method_9971(BlockView var1, Block var2, BlockPos var3, Direction var4, float[] var5, BitSet var6) {
        BlockPos var7 = var6.get(0) ? var3.offset(var4) : var3;
        class_2433 var8 = class_2433.method_9968(var4);
        BlockPos var9 = var7.offset(var8.field_10869[0]);
        BlockPos var10 = var7.offset(var8.field_10869[1]);
        BlockPos var11 = var7.offset(var8.field_10869[2]);
        BlockPos var12 = var7.offset(var8.field_10869[3]);
        int var13 = var2.getBrightness(var1, var9);
        int var14 = var2.getBrightness(var1, var10);
        int var15 = var2.getBrightness(var1, var11);
        int var16 = var2.getBrightness(var1, var12);
        float var17 = var1.getBlockState(var9).getBlock().getAmbientOcclusionLightLevel();
        float var18 = var1.getBlockState(var10).getBlock().getAmbientOcclusionLightLevel();
        float var19 = var1.getBlockState(var11).getBlock().getAmbientOcclusionLightLevel();
        float var20 = var1.getBlockState(var12).getBlock().getAmbientOcclusionLightLevel();
        boolean var21 = var1.getBlockState(var9.offset(var4)).getBlock().isTranslucent();
        boolean var22 = var1.getBlockState(var10.offset(var4)).getBlock().isTranslucent();
        boolean var23 = var1.getBlockState(var11.offset(var4)).getBlock().isTranslucent();
        boolean var24 = var1.getBlockState(var12.offset(var4)).getBlock().isTranslucent();
        float var25;
        int var29;
        if (!var23 && !var21) {
            var25 = var17;
            var29 = var13;
        } else {
            BlockPos var33 = var9.offset(var8.field_10869[2]);
            var25 = var1.getBlockState(var33).getBlock().getAmbientOcclusionLightLevel();
            var29 = var2.getBrightness(var1, var33);
        }

        float var26;
        int var30;
        if (!var24 && !var21) {
            var26 = var17;
            var30 = var13;
        } else {
            BlockPos var60 = var9.offset(var8.field_10869[3]);
            var26 = var1.getBlockState(var60).getBlock().getAmbientOcclusionLightLevel();
            var30 = var2.getBrightness(var1, var60);
        }

        float var27;
        int var31;
        if (!var23 && !var22) {
            var27 = var18;
            var31 = var14;
        } else {
            BlockPos var61 = var10.offset(var8.field_10869[2]);
            var27 = var1.getBlockState(var61).getBlock().getAmbientOcclusionLightLevel();
            var31 = var2.getBrightness(var1, var61);
        }

        float var28;
        int var32;
        if (!var24 && !var22) {
            var28 = var18;
            var32 = var14;
        } else {
            BlockPos var62 = var10.offset(var8.field_10869[3]);
            var28 = var1.getBlockState(var62).getBlock().getAmbientOcclusionLightLevel();
            var32 = var2.getBrightness(var1, var62);
        }

        int var63 = var2.getBrightness(var1, var3);
        if (var6.get(0) || !var1.getBlockState(var3.offset(var4)).getBlock().hasTransparency()) {
            var63 = var2.getBrightness(var1, var3.offset(var4));
        }

        float var34 = var6.get(0)
            ? var1.getBlockState(var7).getBlock().getAmbientOcclusionLightLevel()
            : var1.getBlockState(var3).getBlock().getAmbientOcclusionLightLevel();
        class_2435 var35 = class_2435.method_9975(var4);
        if (var6.get(1) && var8.field_10871) {
            float var64 = (var20 + var17 + var26 + var34) * 0.25F;
            float var65 = (var19 + var17 + var25 + var34) * 0.25F;
            float var66 = (var19 + var18 + var27 + var34) * 0.25F;
            float var67 = (var20 + var18 + var28 + var34) * 0.25F;
            float var40 = var5[var8.field_10872[0].field_10905] * var5[var8.field_10872[1].field_10905];
            float var41 = var5[var8.field_10872[2].field_10905] * var5[var8.field_10872[3].field_10905];
            float var42 = var5[var8.field_10872[4].field_10905] * var5[var8.field_10872[5].field_10905];
            float var43 = var5[var8.field_10872[6].field_10905] * var5[var8.field_10872[7].field_10905];
            float var44 = var5[var8.field_10873[0].field_10905] * var5[var8.field_10873[1].field_10905];
            float var45 = var5[var8.field_10873[2].field_10905] * var5[var8.field_10873[3].field_10905];
            float var46 = var5[var8.field_10873[4].field_10905] * var5[var8.field_10873[5].field_10905];
            float var47 = var5[var8.field_10873[6].field_10905] * var5[var8.field_10873[7].field_10905];
            float var48 = var5[var8.field_10874[0].field_10905] * var5[var8.field_10874[1].field_10905];
            float var49 = var5[var8.field_10874[2].field_10905] * var5[var8.field_10874[3].field_10905];
            float var50 = var5[var8.field_10874[4].field_10905] * var5[var8.field_10874[5].field_10905];
            float var51 = var5[var8.field_10874[6].field_10905] * var5[var8.field_10874[7].field_10905];
            float var52 = var5[var8.field_10875[0].field_10905] * var5[var8.field_10875[1].field_10905];
            float var53 = var5[var8.field_10875[2].field_10905] * var5[var8.field_10875[3].field_10905];
            float var54 = var5[var8.field_10875[4].field_10905] * var5[var8.field_10875[5].field_10905];
            float var55 = var5[var8.field_10875[6].field_10905] * var5[var8.field_10875[7].field_10905];
            this.field_10879[class_2435.method_9974(var35)] = var64 * var40 + var65 * var41 + var66 * var42 + var67 * var43;
            this.field_10879[class_2435.method_9976(var35)] = var64 * var44 + var65 * var45 + var66 * var46 + var67 * var47;
            this.field_10879[class_2435.method_9977(var35)] = var64 * var48 + var65 * var49 + var66 * var50 + var67 * var51;
            this.field_10879[class_2435.method_9978(var35)] = var64 * var52 + var65 * var53 + var66 * var54 + var67 * var55;
            int var56 = this.method_9969(var16, var13, var30, var63);
            int var57 = this.method_9969(var15, var13, var29, var63);
            int var58 = this.method_9969(var15, var14, var31, var63);
            int var59 = this.method_9969(var16, var14, var32, var63);
            this.field_10880[class_2435.method_9974(var35)] = this.method_9970(var56, var57, var58, var59, var40, var41, var42, var43);
            this.field_10880[class_2435.method_9976(var35)] = this.method_9970(var56, var57, var58, var59, var44, var45, var46, var47);
            this.field_10880[class_2435.method_9977(var35)] = this.method_9970(var56, var57, var58, var59, var48, var49, var50, var51);
            this.field_10880[class_2435.method_9978(var35)] = this.method_9970(var56, var57, var58, var59, var52, var53, var54, var55);
        } else {
            float var36 = (var20 + var17 + var26 + var34) * 0.25F;
            float var37 = (var19 + var17 + var25 + var34) * 0.25F;
            float var38 = (var19 + var18 + var27 + var34) * 0.25F;
            float var39 = (var20 + var18 + var28 + var34) * 0.25F;
            this.field_10880[class_2435.method_9974(var35)] = this.method_9969(var16, var13, var30, var63);
            this.field_10880[class_2435.method_9976(var35)] = this.method_9969(var15, var13, var29, var63);
            this.field_10880[class_2435.method_9977(var35)] = this.method_9969(var15, var14, var31, var63);
            this.field_10880[class_2435.method_9978(var35)] = this.method_9969(var16, var14, var32, var63);
            this.field_10879[class_2435.method_9974(var35)] = var36;
            this.field_10879[class_2435.method_9976(var35)] = var37;
            this.field_10879[class_2435.method_9977(var35)] = var38;
            this.field_10879[class_2435.method_9978(var35)] = var39;
        }
    }

    private int method_9969(int var1, int var2, int var3, int var4) {
        if (var1 == 0) {
            var1 = var4;
        }

        if (var2 == 0) {
            var2 = var4;
        }

        if (var3 == 0) {
            var3 = var4;
        }

        return var1 + var2 + var3 + var4 >> 2 & 16711935;
    }

    private int method_9970(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
        int var9 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var6 + (var3 >> 16 & 0xFF) * var7 + (var4 >> 16 & 0xFF) * var8) & 0xFF;
        int var10 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var6 + (var3 & 0xFF) * var7 + (var4 & 0xFF) * var8) & 0xFF;
        return var9 << 16 | var10;
    }
}

