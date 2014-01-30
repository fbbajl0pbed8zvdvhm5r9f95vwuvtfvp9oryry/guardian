package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__AxisDirection;

@Environment(EnvType.CLIENT)
class BlockRenderer__AmbientOcclusionFace {
    public float vertex1Brightness;
    public float vertex2Brightness;
    public float vertex3Brightness;
    public float vertex4Brightness;

    public BlockRenderer__AmbientOcclusionFace(BlockRenderer var1) {
        this.f_1506253 = var1;
    }

    public void compute(Block var1, BlockPos var2, Direction var3, int var4, float var5, float var6, float var7, boolean var8) {
        BlockPos var9 = var2;
        boolean var10 = var3.getAxisDirection() == Direction__AxisDirection.NEGATIVE && this.f_1506253.faceShape[var3.getId()] <= 0.0;
        boolean var11 = var3.getAxisDirection() == Direction__AxisDirection.POSITIVE && this.f_1506253.faceShape[var3.getId()] >= 1.0;
        if (var10 || var11) {
            var9 = var9.offset(var3);
        }

        BlockRenderer__AdjacencyData var12 = BlockRenderer__AdjacencyData.byDirection(var3);
        BlockPos var13 = var9.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[0]);
        BlockPos var14 = var9.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[1]);
        BlockPos var15 = var9.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[2]);
        BlockPos var16 = var9.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[3]);
        int var17 = var1.getLightColor(this.f_1506253.world, var13);
        int var18 = var1.getLightColor(this.f_1506253.world, var14);
        int var19 = var1.getLightColor(this.f_1506253.world, var15);
        int var20 = var1.getLightColor(this.f_1506253.world, var16);
        float var21 = this.f_1506253.world.getBlock(var13).getAmbientOcclusionLight();
        float var22 = this.f_1506253.world.getBlock(var14).getAmbientOcclusionLight();
        float var23 = this.f_1506253.world.getBlock(var15).getAmbientOcclusionLight();
        float var24 = this.f_1506253.world.getBlock(var16).getAmbientOcclusionLight();
        boolean var25 = this.f_1506253.world.getBlock(var13.offset(var3)).isTranslucent();
        boolean var26 = this.f_1506253.world.getBlock(var14.offset(var3)).isTranslucent();
        boolean var27 = this.f_1506253.world.getBlock(var15.offset(var3)).isTranslucent();
        boolean var28 = this.f_1506253.world.getBlock(var16.offset(var3)).isTranslucent();
        float var29;
        int var33;
        if (!var27 && !var25) {
            var29 = var21;
            var33 = var17;
        } else {
            var29 = this.f_1506253.world.getBlock(var13.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[2])).getAmbientOcclusionLight();
            var33 = var1.getLightColor(this.f_1506253.world, var13.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[2]));
        }

        float var30;
        int var34;
        if (!var28 && !var25) {
            var30 = var21;
            var34 = var17;
        } else {
            var30 = this.f_1506253.world.getBlock(var13.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[3])).getAmbientOcclusionLight();
            var34 = var1.getLightColor(this.f_1506253.world, var13.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[3]));
        }

        float var31;
        int var35;
        if (!var27 && !var26) {
            var31 = var22;
            var35 = var18;
        } else {
            var31 = this.f_1506253.world.getBlock(var14.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[2])).getAmbientOcclusionLight();
            var35 = var1.getLightColor(this.f_1506253.world, var14.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[2]));
        }

        float var32;
        int var36;
        if (!var28 && !var26) {
            var32 = var22;
            var36 = var18;
        } else {
            var32 = this.f_1506253.world.getBlock(var14.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[3])).getAmbientOcclusionLight();
            var36 = var1.getLightColor(this.f_1506253.world, var14.offset(BlockRenderer__AdjacencyData.m_5781049(var12)[3]));
        }

        int var37 = var4;
        if (var10 || var11 || !this.f_1506253.world.getBlock(var2.offset(var3)).isSolidRender()) {
            var37 = var1.getLightColor(this.f_1506253.world, var2.offset(var3));
        }

        float var38 = this.f_1506253.world.getBlock(var2.offset(var3)).getAmbientOcclusionLight();
        if (!var8 && BlockRenderer__AdjacencyData.m_7238639(var12)) {
            float var39 = (var24 + var21 + var30 + var38) / 4.0F;
            float var40 = (var23 + var21 + var29 + var38) / 4.0F;
            float var41 = (var23 + var22 + var31 + var38) / 4.0F;
            float var42 = (var24 + var22 + var32 + var38) / 4.0F;
            this.vertex1Brightness = (float)(
                var39
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[1])]
                    + var40
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[3])]
                    + var41
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[5])]
                    + var42
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[7])]
            );
            this.vertex2Brightness = (float)(
                var39
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[1])]
                    + var40
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[3])]
                    + var41
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[5])]
                    + var42
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[7])]
            );
            this.vertex3Brightness = (float)(
                var39
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[1])]
                    + var40
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[3])]
                    + var41
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[5])]
                    + var42
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[7])]
            );
            this.vertex4Brightness = (float)(
                var39
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[1])]
                    + var40
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[3])]
                    + var41
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[5])]
                    + var42
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[7])]
            );
            int var43 = this.blend(var20, var17, var34, var37);
            int var44 = this.blend(var19, var17, var33, var37);
            int var45 = this.blend(var19, var18, var35, var37);
            int var46 = this.blend(var20, var18, var36, var37);
            BlockRenderer.m_6604513(
                this.f_1506253,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[1])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[3])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[5])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_1443121(var12)[7])]
                )
            );
            BlockRenderer.m_6723383(
                this.f_1506253,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[1])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[3])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[5])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_4969518(var12)[7])]
                )
            );
            BlockRenderer.m_8971846(
                this.f_1506253,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[1])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[3])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[5])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_7565679(var12)[7])]
                )
            );
            BlockRenderer.m_8906576(
                this.f_1506253,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[0])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[1])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[2])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[3])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[4])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[5])],
                    this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[6])]
                        * this.f_1506253.faceShape[BlockRenderer__SizeData.m_6720750(BlockRenderer__AdjacencyData.m_0198518(var12)[7])]
                )
            );
        } else {
            this.vertex1Brightness = (var24 + var21 + var30 + var38) / 4.0F;
            this.vertex2Brightness = (var23 + var21 + var29 + var38) / 4.0F;
            this.vertex3Brightness = (var23 + var22 + var31 + var38) / 4.0F;
            this.vertex4Brightness = (var24 + var22 + var32 + var38) / 4.0F;
            BlockRenderer.m_6604513(this.f_1506253, this.blend(var20, var17, var34, var37));
            BlockRenderer.m_6723383(this.f_1506253, this.blend(var19, var17, var33, var37));
            BlockRenderer.m_8971846(this.f_1506253, this.blend(var19, var18, var35, var37));
            BlockRenderer.m_8906576(this.f_1506253, this.blend(var20, var18, var36, var37));
        }

        if (var1.hasColor(var3) && !this.f_1506253.hasForcedSprite()) {
            BlockRenderer.m_1670834(
                this.f_1506253,
                BlockRenderer.m_1239745(
                    this.f_1506253,
                    BlockRenderer.m_2315025(this.f_1506253, BlockRenderer.m_4530158(this.f_1506253, var5 * BlockRenderer__AdjacencyData.m_9091965(var12)))
                )
            );
            BlockRenderer.m_7251010(
                this.f_1506253,
                BlockRenderer.m_0548237(
                    this.f_1506253,
                    BlockRenderer.m_0397159(this.f_1506253, BlockRenderer.m_1254941(this.f_1506253, var6 * BlockRenderer__AdjacencyData.m_9091965(var12)))
                )
            );
            BlockRenderer.m_3550581(
                this.f_1506253,
                BlockRenderer.m_5275601(
                    this.f_1506253,
                    BlockRenderer.m_5509363(this.f_1506253, BlockRenderer.m_4126555(this.f_1506253, var7 * BlockRenderer__AdjacencyData.m_9091965(var12)))
                )
            );
        } else {
            BlockRenderer.m_1670834(
                this.f_1506253,
                BlockRenderer.m_1239745(
                    this.f_1506253,
                    BlockRenderer.m_2315025(this.f_1506253, BlockRenderer.m_4530158(this.f_1506253, BlockRenderer__AdjacencyData.m_9091965(var12)))
                )
            );
            BlockRenderer.m_7251010(
                this.f_1506253,
                BlockRenderer.m_0548237(
                    this.f_1506253,
                    BlockRenderer.m_0397159(this.f_1506253, BlockRenderer.m_1254941(this.f_1506253, BlockRenderer__AdjacencyData.m_9091965(var12)))
                )
            );
            BlockRenderer.m_3550581(
                this.f_1506253,
                BlockRenderer.m_5275601(
                    this.f_1506253,
                    BlockRenderer.m_5509363(this.f_1506253, BlockRenderer.m_4126555(this.f_1506253, BlockRenderer__AdjacencyData.m_9091965(var12)))
                )
            );
        }

        BlockRenderer.m_8965263(this.f_1506253, this.vertex1Brightness);
        BlockRenderer.m_7127787(this.f_1506253, this.vertex1Brightness);
        BlockRenderer.m_3081850(this.f_1506253, this.vertex1Brightness);
        BlockRenderer.m_9199472(this.f_1506253, this.vertex2Brightness);
        BlockRenderer.m_9039180(this.f_1506253, this.vertex2Brightness);
        BlockRenderer.m_3901914(this.f_1506253, this.vertex2Brightness);
        BlockRenderer.m_4420786(this.f_1506253, this.vertex3Brightness);
        BlockRenderer.m_0633112(this.f_1506253, this.vertex3Brightness);
        BlockRenderer.m_0112148(this.f_1506253, this.vertex3Brightness);
        BlockRenderer.m_8121781(this.f_1506253, this.vertex4Brightness);
        BlockRenderer.m_6745641(this.f_1506253, this.vertex4Brightness);
        BlockRenderer.m_0501437(this.f_1506253, this.vertex4Brightness);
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

