package net.minecraft.client.render.block;

import java.util.BitSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockModelRenderer__AmbientOcclusionFace {
    private final float[] brightness;
    private final int[] lightMap;

    public BlockModelRenderer__AmbientOcclusionFace(BlockModelRenderer var1) {
        this.f_64397344 = var1;
        this.brightness = new float[4];
        this.lightMap = new int[4];
    }

    public void compute(WorldView var1, Block var2, BlockPos var3, Direction var4, float[] var5, BitSet var6) {
        BlockPos var7 = var6.get(0) ? var3.offset(var4) : var3;
        BlockModelRenderer__AdjacencyData var8 = BlockModelRenderer__AdjacencyData.byDirection(var4);
        BlockPos var9 = var7.offset(var8.corners[0]);
        BlockPos var10 = var7.offset(var8.corners[1]);
        BlockPos var11 = var7.offset(var8.corners[2]);
        BlockPos var12 = var7.offset(var8.corners[3]);
        int var13 = var2.getLightColor(var1, var9);
        int var14 = var2.getLightColor(var1, var10);
        int var15 = var2.getLightColor(var1, var11);
        int var16 = var2.getLightColor(var1, var12);
        float var17 = var1.getBlockState(var9).getBlock().getAmbientOcclusionLight();
        float var18 = var1.getBlockState(var10).getBlock().getAmbientOcclusionLight();
        float var19 = var1.getBlockState(var11).getBlock().getAmbientOcclusionLight();
        float var20 = var1.getBlockState(var12).getBlock().getAmbientOcclusionLight();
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
            BlockPos var33 = var9.offset(var8.corners[2]);
            var25 = var1.getBlockState(var33).getBlock().getAmbientOcclusionLight();
            var29 = var2.getLightColor(var1, var33);
        }

        float var26;
        int var30;
        if (!var24 && !var21) {
            var26 = var17;
            var30 = var13;
        } else {
            BlockPos var60 = var9.offset(var8.corners[3]);
            var26 = var1.getBlockState(var60).getBlock().getAmbientOcclusionLight();
            var30 = var2.getLightColor(var1, var60);
        }

        float var27;
        int var31;
        if (!var23 && !var22) {
            var27 = var18;
            var31 = var14;
        } else {
            BlockPos var61 = var10.offset(var8.corners[2]);
            var27 = var1.getBlockState(var61).getBlock().getAmbientOcclusionLight();
            var31 = var2.getLightColor(var1, var61);
        }

        float var28;
        int var32;
        if (!var24 && !var22) {
            var28 = var18;
            var32 = var14;
        } else {
            BlockPos var62 = var10.offset(var8.corners[3]);
            var28 = var1.getBlockState(var62).getBlock().getAmbientOcclusionLight();
            var32 = var2.getLightColor(var1, var62);
        }

        int var63 = var2.getLightColor(var1, var3);
        if (var6.get(0) || !var1.getBlockState(var3.offset(var4)).getBlock().isSolidRender()) {
            var63 = var2.getLightColor(var1, var3.offset(var4));
        }

        float var34 = var6.get(0)
            ? var1.getBlockState(var7).getBlock().getAmbientOcclusionLight()
            : var1.getBlockState(var3).getBlock().getAmbientOcclusionLight();
        BlockModelRenderer__AmbientVertexRemap var35 = BlockModelRenderer__AmbientVertexRemap.byDirection(var4);
        if (var6.get(1) && var8.nonCubicWeight) {
            float var64 = (var20 + var17 + var26 + var34) * 0.25F;
            float var65 = (var19 + var17 + var25 + var34) * 0.25F;
            float var66 = (var19 + var18 + var27 + var34) * 0.25F;
            float var67 = (var20 + var18 + var28 + var34) * 0.25F;
            float var40 = var5[var8.vertex1Weights[0].shape] * var5[var8.vertex1Weights[1].shape];
            float var41 = var5[var8.vertex1Weights[2].shape] * var5[var8.vertex1Weights[3].shape];
            float var42 = var5[var8.vertex1Weights[4].shape] * var5[var8.vertex1Weights[5].shape];
            float var43 = var5[var8.vertex1Weights[6].shape] * var5[var8.vertex1Weights[7].shape];
            float var44 = var5[var8.vertex2Weights[0].shape] * var5[var8.vertex2Weights[1].shape];
            float var45 = var5[var8.vertex2Weights[2].shape] * var5[var8.vertex2Weights[3].shape];
            float var46 = var5[var8.vertex2Weights[4].shape] * var5[var8.vertex2Weights[5].shape];
            float var47 = var5[var8.vertex2Weights[6].shape] * var5[var8.vertex2Weights[7].shape];
            float var48 = var5[var8.vertex3Weights[0].shape] * var5[var8.vertex3Weights[1].shape];
            float var49 = var5[var8.vertex3Weights[2].shape] * var5[var8.vertex3Weights[3].shape];
            float var50 = var5[var8.vertex3Weights[4].shape] * var5[var8.vertex3Weights[5].shape];
            float var51 = var5[var8.vertex3Weights[6].shape] * var5[var8.vertex3Weights[7].shape];
            float var52 = var5[var8.vertex4Weights[0].shape] * var5[var8.vertex4Weights[1].shape];
            float var53 = var5[var8.vertex4Weights[2].shape] * var5[var8.vertex4Weights[3].shape];
            float var54 = var5[var8.vertex4Weights[4].shape] * var5[var8.vertex4Weights[5].shape];
            float var55 = var5[var8.vertex4Weights[6].shape] * var5[var8.vertex4Weights[7].shape];
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_05118832(var35)] = var64 * var40 + var65 * var41 + var66 * var42 + var67 * var43;
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_37702476(var35)] = var64 * var44 + var65 * var45 + var66 * var46 + var67 * var47;
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_30772057(var35)] = var64 * var48 + var65 * var49 + var66 * var50 + var67 * var51;
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_14191094(var35)] = var64 * var52 + var65 * var53 + var66 * var54 + var67 * var55;
            int var56 = this.blend(var16, var13, var30, var63);
            int var57 = this.blend(var15, var13, var29, var63);
            int var58 = this.blend(var15, var14, var31, var63);
            int var59 = this.blend(var16, var14, var32, var63);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_05118832(var35)] = this.blend(var56, var57, var58, var59, var40, var41, var42, var43);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_37702476(var35)] = this.blend(var56, var57, var58, var59, var44, var45, var46, var47);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_30772057(var35)] = this.blend(var56, var57, var58, var59, var48, var49, var50, var51);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_14191094(var35)] = this.blend(var56, var57, var58, var59, var52, var53, var54, var55);
        } else {
            float var36 = (var20 + var17 + var26 + var34) * 0.25F;
            float var37 = (var19 + var17 + var25 + var34) * 0.25F;
            float var38 = (var19 + var18 + var27 + var34) * 0.25F;
            float var39 = (var20 + var18 + var28 + var34) * 0.25F;
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_05118832(var35)] = this.blend(var16, var13, var30, var63);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_37702476(var35)] = this.blend(var15, var13, var29, var63);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_30772057(var35)] = this.blend(var15, var14, var31, var63);
            this.lightMap[BlockModelRenderer__AmbientVertexRemap.m_14191094(var35)] = this.blend(var16, var14, var32, var63);
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_05118832(var35)] = var36;
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_37702476(var35)] = var37;
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_30772057(var35)] = var38;
            this.brightness[BlockModelRenderer__AmbientVertexRemap.m_14191094(var35)] = var39;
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

    private int blend(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
        int var9 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var6 + (var3 >> 16 & 0xFF) * var7 + (var4 >> 16 & 0xFF) * var8) & 0xFF;
        int var10 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var6 + (var3 & 0xFF) * var7 + (var4 & 0xFF) * var8) & 0xFF;
        return var9 << 16 | var10;
    }
}

