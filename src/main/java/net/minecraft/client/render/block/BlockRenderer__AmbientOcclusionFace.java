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
        BlockPos var13 = var9.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[0]);
        BlockPos var14 = var9.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[1]);
        BlockPos var15 = var9.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[2]);
        BlockPos var16 = var9.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[3]);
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
            var29 = this.f_31200573.world.getBlock(var13.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[2])).getAmbientOcclusionLight();
            var33 = var1.getLightColor(this.f_31200573.world, var13.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[2]));
        }

        float var30;
        int var34;
        if (!var28 && !var25) {
            var30 = var21;
            var34 = var17;
        } else {
            var30 = this.f_31200573.world.getBlock(var13.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[3])).getAmbientOcclusionLight();
            var34 = var1.getLightColor(this.f_31200573.world, var13.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[3]));
        }

        float var31;
        int var35;
        if (!var27 && !var26) {
            var31 = var22;
            var35 = var18;
        } else {
            var31 = this.f_31200573.world.getBlock(var14.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[2])).getAmbientOcclusionLight();
            var35 = var1.getLightColor(this.f_31200573.world, var14.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[2]));
        }

        float var32;
        int var36;
        if (!var28 && !var26) {
            var32 = var22;
            var36 = var18;
        } else {
            var32 = this.f_31200573.world.getBlock(var14.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[3])).getAmbientOcclusionLight();
            var36 = var1.getLightColor(this.f_31200573.world, var14.offset(BlockRenderer__AdjacencyData.m_22956659(var12)[3]));
        }

        int var37 = var4;
        if (var10 || var11 || !this.f_31200573.world.getBlock(var2.offset(var3)).isSolidRender()) {
            var37 = var1.getLightColor(this.f_31200573.world, var2.offset(var3));
        }

        float var38 = this.f_31200573.world.getBlock(var2.offset(var3)).getAmbientOcclusionLight();
        if (!var8 && BlockRenderer__AdjacencyData.m_55134033(var12)) {
            float var39 = (var24 + var21 + var30 + var38) / 4.0F;
            float var40 = (var23 + var21 + var29 + var38) / 4.0F;
            float var41 = (var23 + var22 + var31 + var38) / 4.0F;
            float var42 = (var24 + var22 + var32 + var38) / 4.0F;
            this.vertex1Brightness = (float)(
                var39
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[1])]
                    + var40
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[3])]
                    + var41
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[5])]
                    + var42
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[7])]
            );
            this.vertex2Brightness = (float)(
                var39
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[1])]
                    + var40
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[3])]
                    + var41
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[5])]
                    + var42
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[7])]
            );
            this.vertex3Brightness = (float)(
                var39
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[1])]
                    + var40
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[3])]
                    + var41
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[5])]
                    + var42
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[7])]
            );
            this.vertex4Brightness = (float)(
                var39
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[1])]
                    + var40
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[3])]
                    + var41
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[5])]
                    + var42
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[7])]
            );
            int var43 = this.blend(var20, var17, var34, var37);
            int var44 = this.blend(var19, var17, var33, var37);
            int var45 = this.blend(var19, var18, var35, var37);
            int var46 = this.blend(var20, var18, var36, var37);
            BlockRenderer.m_78014862(
                this.f_31200573,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[1])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[3])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[5])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_03188490(var12)[7])]
                )
            );
            BlockRenderer.m_29363726(
                this.f_31200573,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[1])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[3])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[5])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_50834429(var12)[7])]
                )
            );
            BlockRenderer.m_62204957(
                this.f_31200573,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[1])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[3])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[5])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_30680309(var12)[7])]
                )
            );
            BlockRenderer.m_72210287(
                this.f_31200573,
                this.blend(
                    var43,
                    var44,
                    var45,
                    var46,
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[0])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[1])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[2])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[3])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[4])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[5])],
                    this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[6])]
                        * this.f_31200573.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__AdjacencyData.m_69566145(var12)[7])]
                )
            );
        } else {
            this.vertex1Brightness = (var24 + var21 + var30 + var38) / 4.0F;
            this.vertex2Brightness = (var23 + var21 + var29 + var38) / 4.0F;
            this.vertex3Brightness = (var23 + var22 + var31 + var38) / 4.0F;
            this.vertex4Brightness = (var24 + var22 + var32 + var38) / 4.0F;
            BlockRenderer.m_78014862(this.f_31200573, this.blend(var20, var17, var34, var37));
            BlockRenderer.m_29363726(this.f_31200573, this.blend(var19, var17, var33, var37));
            BlockRenderer.m_62204957(this.f_31200573, this.blend(var19, var18, var35, var37));
            BlockRenderer.m_72210287(this.f_31200573, this.blend(var20, var18, var36, var37));
        }

        if (var1.hasColor(var3) && !this.f_31200573.hasForcedSprite()) {
            BlockRenderer.m_50786529(
                this.f_31200573,
                BlockRenderer.m_20593163(
                    this.f_31200573,
                    BlockRenderer.m_71789647(this.f_31200573, BlockRenderer.m_64201974(this.f_31200573, var5 * BlockRenderer__AdjacencyData.m_95884598(var12)))
                )
            );
            BlockRenderer.m_38476976(
                this.f_31200573,
                BlockRenderer.m_34244299(
                    this.f_31200573,
                    BlockRenderer.m_54882443(this.f_31200573, BlockRenderer.m_39461072(this.f_31200573, var6 * BlockRenderer__AdjacencyData.m_95884598(var12)))
                )
            );
            BlockRenderer.m_43577313(
                this.f_31200573,
                BlockRenderer.m_05181210(
                    this.f_31200573,
                    BlockRenderer.m_84908377(this.f_31200573, BlockRenderer.m_80039412(this.f_31200573, var7 * BlockRenderer__AdjacencyData.m_95884598(var12)))
                )
            );
        } else {
            BlockRenderer.m_50786529(
                this.f_31200573,
                BlockRenderer.m_20593163(
                    this.f_31200573,
                    BlockRenderer.m_71789647(this.f_31200573, BlockRenderer.m_64201974(this.f_31200573, BlockRenderer__AdjacencyData.m_95884598(var12)))
                )
            );
            BlockRenderer.m_38476976(
                this.f_31200573,
                BlockRenderer.m_34244299(
                    this.f_31200573,
                    BlockRenderer.m_54882443(this.f_31200573, BlockRenderer.m_39461072(this.f_31200573, BlockRenderer__AdjacencyData.m_95884598(var12)))
                )
            );
            BlockRenderer.m_43577313(
                this.f_31200573,
                BlockRenderer.m_05181210(
                    this.f_31200573,
                    BlockRenderer.m_84908377(this.f_31200573, BlockRenderer.m_80039412(this.f_31200573, BlockRenderer__AdjacencyData.m_95884598(var12)))
                )
            );
        }

        BlockRenderer.m_27082545(this.f_31200573, this.vertex1Brightness);
        BlockRenderer.m_42075659(this.f_31200573, this.vertex1Brightness);
        BlockRenderer.m_65094922(this.f_31200573, this.vertex1Brightness);
        BlockRenderer.m_89460011(this.f_31200573, this.vertex2Brightness);
        BlockRenderer.m_07213643(this.f_31200573, this.vertex2Brightness);
        BlockRenderer.m_10626036(this.f_31200573, this.vertex2Brightness);
        BlockRenderer.m_93854165(this.f_31200573, this.vertex3Brightness);
        BlockRenderer.m_91587110(this.f_31200573, this.vertex3Brightness);
        BlockRenderer.m_76247906(this.f_31200573, this.vertex3Brightness);
        BlockRenderer.m_77105661(this.f_31200573, this.vertex4Brightness);
        BlockRenderer.m_98956841(this.f_31200573, this.vertex4Brightness);
        BlockRenderer.m_88071532(this.f_31200573, this.vertex4Brightness);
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

