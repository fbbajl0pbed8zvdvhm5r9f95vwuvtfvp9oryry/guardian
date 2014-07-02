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

    public void compute(Block var1, BlockPos var2, Direction var3) {
        BlockPos var4 = BlockModelRenderer.m_96952140(this.f_64397344).get(0) ? var2.offset(var3) : var2;
        BlockModelRenderer__AdjacencyData var5 = BlockModelRenderer__AdjacencyData.byDirection(var3);
        BlockPos var6 = var4.offset(var5.corners[0]);
        BlockPos var7 = var4.offset(var5.corners[1]);
        BlockPos var8 = var4.offset(var5.corners[2]);
        BlockPos var9 = var4.offset(var5.corners[3]);
        int var10 = var1.getLightColor(this.f_64397344.world, var6);
        int var11 = var1.getLightColor(this.f_64397344.world, var7);
        int var12 = var1.getLightColor(this.f_64397344.world, var8);
        int var13 = var1.getLightColor(this.f_64397344.world, var9);
        float var14 = this.f_64397344.world.getBlockState(var6).getBlock().getAmbientOcclusionLight();
        float var15 = this.f_64397344.world.getBlockState(var7).getBlock().getAmbientOcclusionLight();
        float var16 = this.f_64397344.world.getBlockState(var8).getBlock().getAmbientOcclusionLight();
        float var17 = this.f_64397344.world.getBlockState(var9).getBlock().getAmbientOcclusionLight();
        boolean var18 = this.f_64397344.world.getBlockState(var6.offset(var3)).getBlock().isTranslucent();
        boolean var19 = this.f_64397344.world.getBlockState(var7.offset(var3)).getBlock().isTranslucent();
        boolean var20 = this.f_64397344.world.getBlockState(var8.offset(var3)).getBlock().isTranslucent();
        boolean var21 = this.f_64397344.world.getBlockState(var9.offset(var3)).getBlock().isTranslucent();
        float var22;
        int var26;
        if (!var20 && !var18) {
            var22 = var14;
            var26 = var10;
        } else {
            BlockPos var30 = var6.offset(var5.corners[2]);
            var22 = this.f_64397344.world.getBlockState(var30).getBlock().getAmbientOcclusionLight();
            var26 = var1.getLightColor(this.f_64397344.world, var30);
        }

        float var23;
        int var27;
        if (!var21 && !var18) {
            var23 = var14;
            var27 = var10;
        } else {
            BlockPos var41 = var6.offset(var5.corners[3]);
            var23 = this.f_64397344.world.getBlockState(var41).getBlock().getAmbientOcclusionLight();
            var27 = var1.getLightColor(this.f_64397344.world, var41);
        }

        float var24;
        int var28;
        if (!var20 && !var19) {
            var24 = var15;
            var28 = var11;
        } else {
            BlockPos var42 = var7.offset(var5.corners[2]);
            var24 = this.f_64397344.world.getBlockState(var42).getBlock().getAmbientOcclusionLight();
            var28 = var1.getLightColor(this.f_64397344.world, var42);
        }

        float var25;
        int var29;
        if (!var21 && !var19) {
            var25 = var15;
            var29 = var11;
        } else {
            BlockPos var43 = var7.offset(var5.corners[3]);
            var25 = this.f_64397344.world.getBlockState(var43).getBlock().getAmbientOcclusionLight();
            var29 = var1.getLightColor(this.f_64397344.world, var43);
        }

        int var44 = var1.getLightColor(this.f_64397344.world, var2);
        if (BlockModelRenderer.m_96952140(this.f_64397344).get(0) || !this.f_64397344.world.getBlockState(var2.offset(var3)).getBlock().isSolidRender()) {
            var44 = var1.getLightColor(this.f_64397344.world, var2.offset(var3));
        }

        float var31 = BlockModelRenderer.m_96952140(this.f_64397344).get(0)
            ? this.f_64397344.world.getBlockState(var4).getBlock().getAmbientOcclusionLight()
            : this.f_64397344.world.getBlockState(var2).getBlock().getAmbientOcclusionLight();
        BlockModelRenderer__AmbientVertexRemap var32 = BlockModelRenderer__AmbientVertexRemap.byDirection(var3);
        if (BlockModelRenderer.m_96952140(this.f_64397344).get(1) && var5.nonCubicWeight) {
            float var45 = (var17 + var14 + var23 + var31) * 0.25F;
            float var46 = (var16 + var14 + var22 + var31) * 0.25F;
            float var47 = (var16 + var15 + var24 + var31) * 0.25F;
            float var48 = (var17 + var15 + var25 + var31) * 0.25F;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_05118832(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_05118832(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_05118832(
                var32
            )] = (float)(
                var45 * this.f_64397344.faceShape[var5.vertex1Weights[0].shape] * this.f_64397344.faceShape[var5.vertex1Weights[1].shape]
                    + var46 * this.f_64397344.faceShape[var5.vertex1Weights[2].shape] * this.f_64397344.faceShape[var5.vertex1Weights[3].shape]
                    + var47 * this.f_64397344.faceShape[var5.vertex1Weights[4].shape] * this.f_64397344.faceShape[var5.vertex1Weights[5].shape]
                    + var48 * this.f_64397344.faceShape[var5.vertex1Weights[6].shape] * this.f_64397344.faceShape[var5.vertex1Weights[7].shape]
            );
            this.r[BlockModelRenderer__AmbientVertexRemap.m_37702476(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_37702476(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_37702476(
                var32
            )] = (float)(
                var45 * this.f_64397344.faceShape[var5.vertex2Weights[0].shape] * this.f_64397344.faceShape[var5.vertex2Weights[1].shape]
                    + var46 * this.f_64397344.faceShape[var5.vertex2Weights[2].shape] * this.f_64397344.faceShape[var5.vertex2Weights[3].shape]
                    + var47 * this.f_64397344.faceShape[var5.vertex2Weights[4].shape] * this.f_64397344.faceShape[var5.vertex2Weights[5].shape]
                    + var48 * this.f_64397344.faceShape[var5.vertex2Weights[6].shape] * this.f_64397344.faceShape[var5.vertex2Weights[7].shape]
            );
            this.r[BlockModelRenderer__AmbientVertexRemap.m_30772057(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_30772057(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_30772057(
                var32
            )] = (float)(
                var45 * this.f_64397344.faceShape[var5.vertex3Weights[0].shape] * this.f_64397344.faceShape[var5.vertex3Weights[1].shape]
                    + var46 * this.f_64397344.faceShape[var5.vertex3Weights[2].shape] * this.f_64397344.faceShape[var5.vertex3Weights[3].shape]
                    + var47 * this.f_64397344.faceShape[var5.vertex3Weights[4].shape] * this.f_64397344.faceShape[var5.vertex3Weights[5].shape]
                    + var48 * this.f_64397344.faceShape[var5.vertex3Weights[6].shape] * this.f_64397344.faceShape[var5.vertex3Weights[7].shape]
            );
            this.r[BlockModelRenderer__AmbientVertexRemap.m_14191094(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_14191094(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_14191094(
                var32
            )] = (float)(
                var45 * this.f_64397344.faceShape[var5.vertex4Weights[0].shape] * this.f_64397344.faceShape[var5.vertex4Weights[1].shape]
                    + var46 * this.f_64397344.faceShape[var5.vertex4Weights[2].shape] * this.f_64397344.faceShape[var5.vertex4Weights[3].shape]
                    + var47 * this.f_64397344.faceShape[var5.vertex4Weights[4].shape] * this.f_64397344.faceShape[var5.vertex4Weights[5].shape]
                    + var48 * this.f_64397344.faceShape[var5.vertex4Weights[6].shape] * this.f_64397344.faceShape[var5.vertex4Weights[7].shape]
            );
            int var37 = this.blend(var13, var10, var27, var44);
            int var38 = this.blend(var12, var10, var26, var44);
            int var39 = this.blend(var12, var11, var28, var44);
            int var40 = this.blend(var13, var11, var29, var44);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_05118832(var32)] = this.blend(
                var37,
                var38,
                var39,
                var40,
                this.f_64397344.faceShape[var5.vertex1Weights[0].shape] * this.f_64397344.faceShape[var5.vertex1Weights[1].shape],
                this.f_64397344.faceShape[var5.vertex1Weights[2].shape] * this.f_64397344.faceShape[var5.vertex1Weights[3].shape],
                this.f_64397344.faceShape[var5.vertex1Weights[4].shape] * this.f_64397344.faceShape[var5.vertex1Weights[5].shape],
                this.f_64397344.faceShape[var5.vertex1Weights[6].shape] * this.f_64397344.faceShape[var5.vertex1Weights[7].shape]
            );
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_37702476(var32)] = this.blend(
                var37,
                var38,
                var39,
                var40,
                this.f_64397344.faceShape[var5.vertex2Weights[0].shape] * this.f_64397344.faceShape[var5.vertex2Weights[1].shape],
                this.f_64397344.faceShape[var5.vertex2Weights[2].shape] * this.f_64397344.faceShape[var5.vertex2Weights[3].shape],
                this.f_64397344.faceShape[var5.vertex2Weights[4].shape] * this.f_64397344.faceShape[var5.vertex2Weights[5].shape],
                this.f_64397344.faceShape[var5.vertex2Weights[6].shape] * this.f_64397344.faceShape[var5.vertex2Weights[7].shape]
            );
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_30772057(var32)] = this.blend(
                var37,
                var38,
                var39,
                var40,
                this.f_64397344.faceShape[var5.vertex3Weights[0].shape] * this.f_64397344.faceShape[var5.vertex3Weights[1].shape],
                this.f_64397344.faceShape[var5.vertex3Weights[2].shape] * this.f_64397344.faceShape[var5.vertex3Weights[3].shape],
                this.f_64397344.faceShape[var5.vertex3Weights[4].shape] * this.f_64397344.faceShape[var5.vertex3Weights[5].shape],
                this.f_64397344.faceShape[var5.vertex3Weights[6].shape] * this.f_64397344.faceShape[var5.vertex3Weights[7].shape]
            );
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_14191094(var32)] = this.blend(
                var37,
                var38,
                var39,
                var40,
                this.f_64397344.faceShape[var5.vertex4Weights[0].shape] * this.f_64397344.faceShape[var5.vertex4Weights[1].shape],
                this.f_64397344.faceShape[var5.vertex4Weights[2].shape] * this.f_64397344.faceShape[var5.vertex4Weights[3].shape],
                this.f_64397344.faceShape[var5.vertex4Weights[4].shape] * this.f_64397344.faceShape[var5.vertex4Weights[5].shape],
                this.f_64397344.faceShape[var5.vertex4Weights[6].shape] * this.f_64397344.faceShape[var5.vertex4Weights[7].shape]
            );
        } else {
            float var33 = (var17 + var14 + var23 + var31) * 0.25F;
            float var34 = (var16 + var14 + var22 + var31) * 0.25F;
            float var35 = (var16 + var15 + var24 + var31) * 0.25F;
            float var36 = (var17 + var15 + var25 + var31) * 0.25F;
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_05118832(var32)] = this.blend(var13, var10, var27, var44);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_37702476(var32)] = this.blend(var12, var10, var26, var44);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_30772057(var32)] = this.blend(var12, var11, var28, var44);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_14191094(var32)] = this.blend(var13, var11, var29, var44);
            this.r[BlockModelRenderer__AmbientVertexRemap.m_05118832(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_05118832(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_05118832(
                var32
            )] = var33;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_37702476(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_37702476(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_37702476(
                var32
            )] = var34;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_30772057(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_30772057(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_30772057(
                var32
            )] = var35;
            this.r[BlockModelRenderer__AmbientVertexRemap.m_14191094(var32)] = this.g[BlockModelRenderer__AmbientVertexRemap.m_14191094(var32)] = this.b[BlockModelRenderer__AmbientVertexRemap.m_14191094(
                var32
            )] = var36;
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

