package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class BlockModelRenderer__AmbientOcclusionFace {
    public float f_79127996;
    public float f_45037629;
    public float f_02648995;
    public float f_17207550;

    public BlockModelRenderer__AmbientOcclusionFace(BlockModelRenderer var1) {
        this.f_64397344 = var1;
    }

    public void compute(Block var1, BlockPos var2, Direction var3) {
        BlockPos var4 = var2.offset(var3);
        BlockRenderer__AdjacencyData var5 = BlockRenderer__AdjacencyData.byDirection(var3);
        BlockPos var6 = var4.offset(var5.corners[0]);
        BlockPos var7 = var4.offset(var5.corners[1]);
        BlockPos var8 = var4.offset(var5.corners[2]);
        BlockPos var9 = var4.offset(var5.corners[3]);
        int var10 = var1.getLightColor(this.f_64397344.world, var6);
        int var11 = var1.getLightColor(this.f_64397344.world, var7);
        int var12 = var1.getLightColor(this.f_64397344.world, var8);
        int var13 = var1.getLightColor(this.f_64397344.world, var9);
        float var14 = this.f_64397344.world.getBlock(var6).getAmbientOcclusionLight();
        float var15 = this.f_64397344.world.getBlock(var7).getAmbientOcclusionLight();
        float var16 = this.f_64397344.world.getBlock(var8).getAmbientOcclusionLight();
        float var17 = this.f_64397344.world.getBlock(var9).getAmbientOcclusionLight();
        boolean var18 = this.f_64397344.world.getBlock(var6.offset(var3)).isTranslucent();
        boolean var19 = this.f_64397344.world.getBlock(var7.offset(var3)).isTranslucent();
        boolean var20 = this.f_64397344.world.getBlock(var8.offset(var3)).isTranslucent();
        boolean var21 = this.f_64397344.world.getBlock(var9.offset(var3)).isTranslucent();
        float var22;
        int var26;
        if (!var20 && !var18) {
            var22 = var14;
            var26 = var10;
        } else {
            BlockPos var30 = var6.offset(var5.corners[2]);
            var22 = this.f_64397344.world.getBlock(var30).getAmbientOcclusionLight();
            var26 = var1.getLightColor(this.f_64397344.world, var30);
        }

        float var23;
        int var27;
        if (!var21 && !var18) {
            var23 = var14;
            var27 = var10;
        } else {
            BlockPos var32 = var6.offset(var5.corners[3]);
            var23 = this.f_64397344.world.getBlock(var32).getAmbientOcclusionLight();
            var27 = var1.getLightColor(this.f_64397344.world, var32);
        }

        float var24;
        int var28;
        if (!var20 && !var19) {
            var24 = var15;
            var28 = var11;
        } else {
            BlockPos var33 = var7.offset(var5.corners[2]);
            var24 = this.f_64397344.world.getBlock(var33).getAmbientOcclusionLight();
            var28 = var1.getLightColor(this.f_64397344.world, var33);
        }

        float var25;
        int var29;
        if (!var21 && !var19) {
            var25 = var15;
            var29 = var11;
        } else {
            BlockPos var34 = var7.offset(var5.corners[3]);
            var25 = this.f_64397344.world.getBlock(var34).getAmbientOcclusionLight();
            var29 = var1.getLightColor(this.f_64397344.world, var34);
        }

        int var35 = var1.getLightColor(this.f_64397344.world, var4);
        float var31 = this.f_64397344.world.getBlock(var4).getAmbientOcclusionLight();
        this.f_79127996 = (var17 + var14 + var23 + var31) / 4.0F;
        this.f_45037629 = (var16 + var14 + var22 + var31) / 4.0F;
        this.f_02648995 = (var16 + var15 + var24 + var31) / 4.0F;
        this.f_17207550 = (var17 + var15 + var25 + var31) / 4.0F;
        this.f_64397344.vertex1Brightness = this.blend(var13, var10, var27, var35);
        this.f_64397344.vertex2Brightness = this.blend(var12, var10, var26, var35);
        this.f_64397344.vertex3Brightness = this.blend(var12, var11, var28, var35);
        this.f_64397344.vertex4Brightness = this.blend(var13, var11, var29, var35);
        this.f_64397344.vertex1R = this.f_64397344.vertex1G = this.f_64397344.vertex1B = var5.weight * this.f_79127996;
        this.f_64397344.vertex2R = this.f_64397344.vertex2G = this.f_64397344.vertex2B = var5.weight * this.f_45037629;
        this.f_64397344.vertex3R = this.f_64397344.vertex3G = this.f_64397344.vertex3B = var5.weight * this.f_02648995;
        this.f_64397344.vertex4R = this.f_64397344.vertex4G = this.f_64397344.vertex4B = var5.weight * this.f_17207550;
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
}

