package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__AxisDirection;

@Environment(EnvType.CLIENT)
public class BlockRenderer__AmbientOcclusionFace {
    protected float vertex1Brightness;
    protected float vertex2Brightness;
    protected float vertex3Brightness;
    protected float vertex4Brightness;

    public BlockRenderer__AmbientOcclusionFace(BlockRenderer var1) {
        this.f_31200573 = var1;
    }

    public void compute(Block var1, BlockPos var2, Direction var3, int var4, float var5, float var6, float var7, boolean var8) {
        BlockPos var9 = var2;
        boolean var10 = var3.getAxisDirection() == Direction__AxisDirection.NEGATIVE && this.f_31200573.faceShape[var3.getId()] <= 0.0;
        boolean var11 = var3.getAxisDirection() == Direction__AxisDirection.POSITIVE && this.f_31200573.faceShape[var3.getId()] >= 1.0;
        if (var10 || var11) {
            var9 = var9.offset(var3);
        }

        BlockRenderer__AdjacencyData var12 = BlockRenderer__AdjacencyData.byDirection(var3);
        BlockPos var13 = var9.offset(var12.corners[0]);
        BlockPos var14 = var9.offset(var12.corners[1]);
        BlockPos var15 = var9.offset(var12.corners[2]);
        BlockPos var16 = var9.offset(var12.corners[3]);
        int var17 = var1.getLightColor(this.f_31200573.world, var13);
        int var18 = var1.getLightColor(this.f_31200573.world, var14);
        int var19 = var1.getLightColor(this.f_31200573.world, var15);
        int var20 = var1.getLightColor(this.f_31200573.world, var16);
        float var21 = this.f_31200573.world.getBlock(var13).getAmbientOcclusionLight();
        float var22 = this.f_31200573.world.getBlock(var14).getAmbientOcclusionLight();
        float var23 = this.f_31200573.world.getBlock(var15).getAmbientOcclusionLight();
        float var24 = this.f_31200573.world.getBlock(var16).getAmbientOcclusionLight();
        boolean var25 = this.f_31200573.world.getBlock(var13.offset(var3)).isTranslucent();
        boolean var26 = this.f_31200573.world.getBlock(var14.offset(var3)).isTranslucent();
        boolean var27 = this.f_31200573.world.getBlock(var15.offset(var3)).isTranslucent();
        boolean var28 = this.f_31200573.world.getBlock(var16.offset(var3)).isTranslucent();
        float var29;
        int var33;
        if (!var27 && !var25) {
            var29 = var21;
            var33 = var17;
        } else {
            var29 = this.f_31200573.world.getBlock(var13.offset(var12.corners[2])).getAmbientOcclusionLight();
            var33 = var1.getLightColor(this.f_31200573.world, var13.offset(var12.corners[2]));
        }

        float var30;
        int var34;
        if (!var28 && !var25) {
            var30 = var21;
            var34 = var17;
        } else {
            var30 = this.f_31200573.world.getBlock(var13.offset(var12.corners[3])).getAmbientOcclusionLight();
            var34 = var1.getLightColor(this.f_31200573.world, var13.offset(var12.corners[3]));
        }

        float var31;
        int var35;
        if (!var27 && !var26) {
            var31 = var22;
            var35 = var18;
        } else {
            var31 = this.f_31200573.world.getBlock(var14.offset(var12.corners[2])).getAmbientOcclusionLight();
            var35 = var1.getLightColor(this.f_31200573.world, var14.offset(var12.corners[2]));
        }

        float var32;
        int var36;
        if (!var28 && !var26) {
            var32 = var22;
            var36 = var18;
        } else {
            var32 = this.f_31200573.world.getBlock(var14.offset(var12.corners[3])).getAmbientOcclusionLight();
            var36 = var1.getLightColor(this.f_31200573.world, var14.offset(var12.corners[3]));
        }

        int var37 = var4;
        if (var10 || var11 || !this.f_31200573.world.getBlock(var2.offset(var3)).isSolidRender()) {
            var37 = var1.getLightColor(this.f_31200573.world, var2.offset(var3));
        }

        float var38 = this.f_31200573.world.getBlock(var2.offset(var3)).getAmbientOcclusionLight();
        if (!var8 && var12.nonCubicWeight) {
            float var39 = (var24 + var21 + var30 + var38) / 4.0F;
            float var40 = (var23 + var21 + var29 + var38) / 4.0F;
            float var41 = (var23 + var22 + var31 + var38) / 4.0F;
            float var42 = (var24 + var22 + var32 + var38) / 4.0F;
            this.vertex1Brightness = (float)(
                var39 * this.f_31200573.faceShape[var12.vertex1Weights[0].shape] * this.f_31200573.faceShape[var12.vertex1Weights[1].shape]
                    + var40 * this.f_31200573.faceShape[var12.vertex1Weights[2].shape] * this.f_31200573.faceShape[var12.vertex1Weights[3].shape]
                    + var41 * this.f_31200573.faceShape[var12.vertex1Weights[4].shape] * this.f_31200573.faceShape[var12.vertex1Weights[5].shape]
                    + var42 * this.f_31200573.faceShape[var12.vertex1Weights[6].shape] * this.f_31200573.faceShape[var12.vertex1Weights[7].shape]
            );
            this.vertex2Brightness = (float)(
                var39 * this.f_31200573.faceShape[var12.vertex2Weights[0].shape] * this.f_31200573.faceShape[var12.vertex2Weights[1].shape]
                    + var40 * this.f_31200573.faceShape[var12.vertex2Weights[2].shape] * this.f_31200573.faceShape[var12.vertex2Weights[3].shape]
                    + var41 * this.f_31200573.faceShape[var12.vertex2Weights[4].shape] * this.f_31200573.faceShape[var12.vertex2Weights[5].shape]
                    + var42 * this.f_31200573.faceShape[var12.vertex2Weights[6].shape] * this.f_31200573.faceShape[var12.vertex2Weights[7].shape]
            );
            this.vertex3Brightness = (float)(
                var39 * this.f_31200573.faceShape[var12.vertex3Weights[0].shape] * this.f_31200573.faceShape[var12.vertex3Weights[1].shape]
                    + var40 * this.f_31200573.faceShape[var12.vertex3Weights[2].shape] * this.f_31200573.faceShape[var12.vertex3Weights[3].shape]
                    + var41 * this.f_31200573.faceShape[var12.vertex3Weights[4].shape] * this.f_31200573.faceShape[var12.vertex3Weights[5].shape]
                    + var42 * this.f_31200573.faceShape[var12.vertex3Weights[6].shape] * this.f_31200573.faceShape[var12.vertex3Weights[7].shape]
            );
            this.vertex4Brightness = (float)(
                var39 * this.f_31200573.faceShape[var12.vertex4Weights[0].shape] * this.f_31200573.faceShape[var12.vertex4Weights[1].shape]
                    + var40 * this.f_31200573.faceShape[var12.vertex4Weights[2].shape] * this.f_31200573.faceShape[var12.vertex4Weights[3].shape]
                    + var41 * this.f_31200573.faceShape[var12.vertex4Weights[4].shape] * this.f_31200573.faceShape[var12.vertex4Weights[5].shape]
                    + var42 * this.f_31200573.faceShape[var12.vertex4Weights[6].shape] * this.f_31200573.faceShape[var12.vertex4Weights[7].shape]
            );
            int var43 = this.blend(var20, var17, var34, var37);
            int var44 = this.blend(var19, var17, var33, var37);
            int var45 = this.blend(var19, var18, var35, var37);
            int var46 = this.blend(var20, var18, var36, var37);
            this.f_31200573.vertex1Brightness = this.blend(
                var43,
                var44,
                var45,
                var46,
                this.f_31200573.faceShape[var12.vertex1Weights[0].shape] * this.f_31200573.faceShape[var12.vertex1Weights[1].shape],
                this.f_31200573.faceShape[var12.vertex1Weights[2].shape] * this.f_31200573.faceShape[var12.vertex1Weights[3].shape],
                this.f_31200573.faceShape[var12.vertex1Weights[4].shape] * this.f_31200573.faceShape[var12.vertex1Weights[5].shape],
                this.f_31200573.faceShape[var12.vertex1Weights[6].shape] * this.f_31200573.faceShape[var12.vertex1Weights[7].shape]
            );
            this.f_31200573.vertex2Brightness = this.blend(
                var43,
                var44,
                var45,
                var46,
                this.f_31200573.faceShape[var12.vertex2Weights[0].shape] * this.f_31200573.faceShape[var12.vertex2Weights[1].shape],
                this.f_31200573.faceShape[var12.vertex2Weights[2].shape] * this.f_31200573.faceShape[var12.vertex2Weights[3].shape],
                this.f_31200573.faceShape[var12.vertex2Weights[4].shape] * this.f_31200573.faceShape[var12.vertex2Weights[5].shape],
                this.f_31200573.faceShape[var12.vertex2Weights[6].shape] * this.f_31200573.faceShape[var12.vertex2Weights[7].shape]
            );
            this.f_31200573.vertex3Brightness = this.blend(
                var43,
                var44,
                var45,
                var46,
                this.f_31200573.faceShape[var12.vertex3Weights[0].shape] * this.f_31200573.faceShape[var12.vertex3Weights[1].shape],
                this.f_31200573.faceShape[var12.vertex3Weights[2].shape] * this.f_31200573.faceShape[var12.vertex3Weights[3].shape],
                this.f_31200573.faceShape[var12.vertex3Weights[4].shape] * this.f_31200573.faceShape[var12.vertex3Weights[5].shape],
                this.f_31200573.faceShape[var12.vertex3Weights[6].shape] * this.f_31200573.faceShape[var12.vertex3Weights[7].shape]
            );
            this.f_31200573.vertex4Brightness = this.blend(
                var43,
                var44,
                var45,
                var46,
                this.f_31200573.faceShape[var12.vertex4Weights[0].shape] * this.f_31200573.faceShape[var12.vertex4Weights[1].shape],
                this.f_31200573.faceShape[var12.vertex4Weights[2].shape] * this.f_31200573.faceShape[var12.vertex4Weights[3].shape],
                this.f_31200573.faceShape[var12.vertex4Weights[4].shape] * this.f_31200573.faceShape[var12.vertex4Weights[5].shape],
                this.f_31200573.faceShape[var12.vertex4Weights[6].shape] * this.f_31200573.faceShape[var12.vertex4Weights[7].shape]
            );
        } else {
            this.vertex1Brightness = (var24 + var21 + var30 + var38) / 4.0F;
            this.vertex2Brightness = (var23 + var21 + var29 + var38) / 4.0F;
            this.vertex3Brightness = (var23 + var22 + var31 + var38) / 4.0F;
            this.vertex4Brightness = (var24 + var22 + var32 + var38) / 4.0F;
            this.f_31200573.vertex1Brightness = this.blend(var20, var17, var34, var37);
            this.f_31200573.vertex2Brightness = this.blend(var19, var17, var33, var37);
            this.f_31200573.vertex3Brightness = this.blend(var19, var18, var35, var37);
            this.f_31200573.vertex4Brightness = this.blend(var20, var18, var36, var37);
        }

        if (var1.hasColor(var3) && !this.f_31200573.hasForcedSprite()) {
            this.f_31200573.vertex1R = this.f_31200573.vertex2R = this.f_31200573.vertex3R = this.f_31200573.vertex4R = var5 * var12.weight;
            this.f_31200573.vertex1G = this.f_31200573.vertex2G = this.f_31200573.vertex3G = this.f_31200573.vertex4G = var6 * var12.weight;
            this.f_31200573.vertex1B = this.f_31200573.vertex2B = this.f_31200573.vertex3B = this.f_31200573.vertex4B = var7 * var12.weight;
        } else {
            this.f_31200573.vertex1R = this.f_31200573.vertex2R = this.f_31200573.vertex3R = this.f_31200573.vertex4R = var12.weight;
            this.f_31200573.vertex1G = this.f_31200573.vertex2G = this.f_31200573.vertex3G = this.f_31200573.vertex4G = var12.weight;
            this.f_31200573.vertex1B = this.f_31200573.vertex2B = this.f_31200573.vertex3B = this.f_31200573.vertex4B = var12.weight;
        }

        this.f_31200573.vertex1R = this.f_31200573.vertex1R * this.vertex1Brightness;
        this.f_31200573.vertex1G = this.f_31200573.vertex1G * this.vertex1Brightness;
        this.f_31200573.vertex1B = this.f_31200573.vertex1B * this.vertex1Brightness;
        this.f_31200573.vertex2R = this.f_31200573.vertex2R * this.vertex2Brightness;
        this.f_31200573.vertex2G = this.f_31200573.vertex2G * this.vertex2Brightness;
        this.f_31200573.vertex2B = this.f_31200573.vertex2B * this.vertex2Brightness;
        this.f_31200573.vertex3R = this.f_31200573.vertex3R * this.vertex3Brightness;
        this.f_31200573.vertex3G = this.f_31200573.vertex3G * this.vertex3Brightness;
        this.f_31200573.vertex3B = this.f_31200573.vertex3B * this.vertex3Brightness;
        this.f_31200573.vertex4R = this.f_31200573.vertex4R * this.vertex4Brightness;
        this.f_31200573.vertex4G = this.f_31200573.vertex4G * this.vertex4Brightness;
        this.f_31200573.vertex4B = this.f_31200573.vertex4B * this.vertex4Brightness;
    }

    private int blend(int var1, int var2, int var3, int var4) {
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

    private int blend(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11) {
        int var13 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var7 + (var3 >> 16 & 0xFF) * var9 + (var4 >> 16 & 0xFF) * var11) & 0xFF;
        int var14 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var7 + (var3 & 0xFF) * var9 + (var4 & 0xFF) * var11) & 0xFF;
        return var13 << 16 | var14;
    }
}

