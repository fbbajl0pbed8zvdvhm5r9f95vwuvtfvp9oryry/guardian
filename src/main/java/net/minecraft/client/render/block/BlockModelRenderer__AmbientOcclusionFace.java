package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class BlockModelRenderer__AmbientOcclusionFace {
    private final float[] r;
    private final float[] g;
    private final float[] b;
    private final int[] lightMap;

    public BlockModelRenderer__AmbientOcclusionFace(BlockModelRenderer var1) {
        this.f_64397344 = var1;
        this.r = new float[4];
        this.g = new float[4];
        this.b = new float[4];
        this.lightMap = new int[4];
    }

    public void compute(Block var1, BlockPos var2, Direction var3, boolean var4) {
        BlockPos var5 = var4 ? var2.offset(var3) : var2;
        BlockRenderer__AdjacencyData var6 = BlockRenderer__AdjacencyData.byDirection(var3);
        BlockPos var7 = var5.offset(var6.corners[0]);
        BlockPos var8 = var5.offset(var6.corners[1]);
        BlockPos var9 = var5.offset(var6.corners[2]);
        BlockPos var10 = var5.offset(var6.corners[3]);
        int var11 = var1.getLightColor(this.f_64397344.world, var7);
        int var12 = var1.getLightColor(this.f_64397344.world, var8);
        int var13 = var1.getLightColor(this.f_64397344.world, var9);
        int var14 = var1.getLightColor(this.f_64397344.world, var10);
        float var15 = this.f_64397344.world.getBlock(var7).getAmbientOcclusionLight();
        float var16 = this.f_64397344.world.getBlock(var8).getAmbientOcclusionLight();
        float var17 = this.f_64397344.world.getBlock(var9).getAmbientOcclusionLight();
        float var18 = this.f_64397344.world.getBlock(var10).getAmbientOcclusionLight();
        boolean var19 = this.f_64397344.world.getBlock(var7.offset(var3)).isTranslucent();
        boolean var20 = this.f_64397344.world.getBlock(var8.offset(var3)).isTranslucent();
        boolean var21 = this.f_64397344.world.getBlock(var9.offset(var3)).isTranslucent();
        boolean var22 = this.f_64397344.world.getBlock(var10.offset(var3)).isTranslucent();
        float var23;
        int var27;
        if (!var21 && !var19) {
            var23 = var15;
            var27 = var11;
        } else {
            BlockPos var31 = var7.offset(var6.corners[2]);
            var23 = this.f_64397344.world.getBlock(var31).getAmbientOcclusionLight();
            var27 = var1.getLightColor(this.f_64397344.world, var31);
        }

        float var24;
        int var28;
        if (!var22 && !var19) {
            var24 = var15;
            var28 = var11;
        } else {
            BlockPos var42 = var7.offset(var6.corners[3]);
            var24 = this.f_64397344.world.getBlock(var42).getAmbientOcclusionLight();
            var28 = var1.getLightColor(this.f_64397344.world, var42);
        }

        float var25;
        int var29;
        if (!var21 && !var20) {
            var25 = var16;
            var29 = var12;
        } else {
            BlockPos var43 = var8.offset(var6.corners[2]);
            var25 = this.f_64397344.world.getBlock(var43).getAmbientOcclusionLight();
            var29 = var1.getLightColor(this.f_64397344.world, var43);
        }

        float var26;
        int var30;
        if (!var22 && !var20) {
            var26 = var16;
            var30 = var12;
        } else {
            BlockPos var44 = var8.offset(var6.corners[3]);
            var26 = this.f_64397344.world.getBlock(var44).getAmbientOcclusionLight();
            var30 = var1.getLightColor(this.f_64397344.world, var44);
        }

        int var45 = var4 ? var1.getLightColor(this.f_64397344.world, var5) : var1.getLightColor(this.f_64397344.world, var2);
        float var32 = var4 ? this.f_64397344.world.getBlock(var5).getAmbientOcclusionLight() : this.f_64397344.world.getBlock(var2).getAmbientOcclusionLight();
        BlockModelRenderer__AmbientVertexRemap var33 = BlockModelRenderer__AmbientVertexRemap.byDirection(var3);
        if (!var4 && var6.nonCubicWeight) {
            float var46 = (var18 + var15 + var24 + var32) * 0.25F;
            float var47 = (var17 + var15 + var23 + var32) * 0.25F;
            float var48 = (var17 + var16 + var25 + var32) * 0.25F;
            float var49 = (var18 + var16 + var26 + var32) * 0.25F;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_05118832(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_05118832(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_05118832(
                var33
            )] = (float)(
                var46 * this.f_64397344.faceShape[var6.vertex1Weights[0].shape] * this.f_64397344.faceShape[var6.vertex1Weights[1].shape]
                    + var47 * this.f_64397344.faceShape[var6.vertex1Weights[2].shape] * this.f_64397344.faceShape[var6.vertex1Weights[3].shape]
                    + var48 * this.f_64397344.faceShape[var6.vertex1Weights[4].shape] * this.f_64397344.faceShape[var6.vertex1Weights[5].shape]
                    + var49 * this.f_64397344.faceShape[var6.vertex1Weights[6].shape] * this.f_64397344.faceShape[var6.vertex1Weights[7].shape]
            );
            this.r[BlockModelRenderer__AmbientVertexRemap.m_37702476(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_37702476(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_37702476(
                var33
            )] = (float)(
                var46 * this.f_64397344.faceShape[var6.vertex2Weights[0].shape] * this.f_64397344.faceShape[var6.vertex2Weights[1].shape]
                    + var47 * this.f_64397344.faceShape[var6.vertex2Weights[2].shape] * this.f_64397344.faceShape[var6.vertex2Weights[3].shape]
                    + var48 * this.f_64397344.faceShape[var6.vertex2Weights[4].shape] * this.f_64397344.faceShape[var6.vertex2Weights[5].shape]
                    + var49 * this.f_64397344.faceShape[var6.vertex2Weights[6].shape] * this.f_64397344.faceShape[var6.vertex2Weights[7].shape]
            );
            this.r[BlockModelRenderer__AmbientVertexRemap.m_30772057(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_30772057(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_30772057(
                var33
            )] = (float)(
                var46 * this.f_64397344.faceShape[var6.vertex3Weights[0].shape] * this.f_64397344.faceShape[var6.vertex3Weights[1].shape]
                    + var47 * this.f_64397344.faceShape[var6.vertex3Weights[2].shape] * this.f_64397344.faceShape[var6.vertex3Weights[3].shape]
                    + var48 * this.f_64397344.faceShape[var6.vertex3Weights[4].shape] * this.f_64397344.faceShape[var6.vertex3Weights[5].shape]
                    + var49 * this.f_64397344.faceShape[var6.vertex3Weights[6].shape] * this.f_64397344.faceShape[var6.vertex3Weights[7].shape]
            );
            this.r[BlockModelRenderer__AmbientVertexRemap.m_14191094(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_14191094(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_14191094(
                var33
            )] = (float)(
                var46 * this.f_64397344.faceShape[var6.vertex4Weights[0].shape] * this.f_64397344.faceShape[var6.vertex4Weights[1].shape]
                    + var47 * this.f_64397344.faceShape[var6.vertex4Weights[2].shape] * this.f_64397344.faceShape[var6.vertex4Weights[3].shape]
                    + var48 * this.f_64397344.faceShape[var6.vertex4Weights[4].shape] * this.f_64397344.faceShape[var6.vertex4Weights[5].shape]
                    + var49 * this.f_64397344.faceShape[var6.vertex4Weights[6].shape] * this.f_64397344.faceShape[var6.vertex4Weights[7].shape]
            );
            int var38 = this.blend(var14, var11, var28, var45);
            int var39 = this.blend(var13, var11, var27, var45);
            int var40 = this.blend(var13, var12, var29, var45);
            int var41 = this.blend(var14, var12, var30, var45);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_05118832(var33)] = this.blend(
                var38,
                var39,
                var40,
                var41,
                this.f_64397344.faceShape[var6.vertex1Weights[0].shape] * this.f_64397344.faceShape[var6.vertex1Weights[1].shape],
                this.f_64397344.faceShape[var6.vertex1Weights[2].shape] * this.f_64397344.faceShape[var6.vertex1Weights[3].shape],
                this.f_64397344.faceShape[var6.vertex1Weights[4].shape] * this.f_64397344.faceShape[var6.vertex1Weights[5].shape],
                this.f_64397344.faceShape[var6.vertex1Weights[6].shape] * this.f_64397344.faceShape[var6.vertex1Weights[7].shape]
            );
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_37702476(var33)] = this.blend(
                var38,
                var39,
                var40,
                var41,
                this.f_64397344.faceShape[var6.vertex2Weights[0].shape] * this.f_64397344.faceShape[var6.vertex2Weights[1].shape],
                this.f_64397344.faceShape[var6.vertex2Weights[2].shape] * this.f_64397344.faceShape[var6.vertex2Weights[3].shape],
                this.f_64397344.faceShape[var6.vertex2Weights[4].shape] * this.f_64397344.faceShape[var6.vertex2Weights[5].shape],
                this.f_64397344.faceShape[var6.vertex2Weights[6].shape] * this.f_64397344.faceShape[var6.vertex2Weights[7].shape]
            );
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_30772057(var33)] = this.blend(
                var38,
                var39,
                var40,
                var41,
                this.f_64397344.faceShape[var6.vertex3Weights[0].shape] * this.f_64397344.faceShape[var6.vertex3Weights[1].shape],
                this.f_64397344.faceShape[var6.vertex3Weights[2].shape] * this.f_64397344.faceShape[var6.vertex3Weights[3].shape],
                this.f_64397344.faceShape[var6.vertex3Weights[4].shape] * this.f_64397344.faceShape[var6.vertex3Weights[5].shape],
                this.f_64397344.faceShape[var6.vertex3Weights[6].shape] * this.f_64397344.faceShape[var6.vertex3Weights[7].shape]
            );
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_14191094(var33)] = this.blend(
                var38,
                var39,
                var40,
                var41,
                this.f_64397344.faceShape[var6.vertex4Weights[0].shape] * this.f_64397344.faceShape[var6.vertex4Weights[1].shape],
                this.f_64397344.faceShape[var6.vertex4Weights[2].shape] * this.f_64397344.faceShape[var6.vertex4Weights[3].shape],
                this.f_64397344.faceShape[var6.vertex4Weights[4].shape] * this.f_64397344.faceShape[var6.vertex4Weights[5].shape],
                this.f_64397344.faceShape[var6.vertex4Weights[6].shape] * this.f_64397344.faceShape[var6.vertex4Weights[7].shape]
            );
        } else {
            float var34 = (var18 + var15 + var24 + var32) * 0.25F;
            float var35 = (var17 + var15 + var23 + var32) * 0.25F;
            float var36 = (var17 + var16 + var25 + var32) * 0.25F;
            float var37 = (var18 + var16 + var26 + var32) * 0.25F;
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_05118832(var33)] = this.blend(var14, var11, var28, var45);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_37702476(var33)] = this.blend(var13, var11, var27, var45);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_30772057(var33)] = this.blend(var13, var12, var29, var45);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_14191094(var33)] = this.blend(var14, var12, var30, var45);
            this.r[BlockModelRenderer__AmbientVertexRemap.m_05118832(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_05118832(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_05118832(
                var33
            )] = var34;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_37702476(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_37702476(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_37702476(
                var33
            )] = var35;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_30772057(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_30772057(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_30772057(
                var33
            )] = var36;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_14191094(var33)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_14191094(var33)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_14191094(
                var33
            )] = var37;
        }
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

