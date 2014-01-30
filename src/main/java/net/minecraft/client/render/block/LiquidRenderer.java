package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class LiquidRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateLiquid((LiquidBlock)var1, var2);
    }

    public boolean tesselateLiquid(LiquidBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        boolean var8 = var1.shouldRenderFace(this.world, var2.up(), Direction.UP);
        boolean var9 = var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN);
        boolean[] var10 = new boolean[]{
            var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH),
            var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH),
            var1.shouldRenderFace(this.world, var2.west(), Direction.WEST),
            var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)
        };
        if (!var8 && !var9 && !var10[0] && !var10[1] && !var10[2] && !var10[3]) {
            return false;
        }

        boolean var11 = false;
        float var12 = 0.5F;
        float var13 = 1.0F;
        float var14 = 0.8F;
        float var15 = 0.6F;
        double var16 = 0.0;
        double var18 = 1.0;
        Material var20 = var1.getMaterial();
        int var21 = this.world.getBlockMetadata(var2);
        double var22 = this.getLiquidHeight(var2, var20);
        double var24 = this.getLiquidHeight(var2.south(), var20);
        double var26 = this.getLiquidHeight(var2.east().south(), var20);
        double var28 = this.getLiquidHeight(var2.east(), var20);
        double var30 = var2.getX();
        double var32 = var2.getY();
        double var34 = var2.getZ();
        double var36 = 0.001F;
        if (this.renderFaceAlways || var8) {
            var11 = true;
            Sprite var38 = this.getSprite(var1, Direction.UP, var21);
            float var39 = (float)LiquidBlock.getFlowAngle(this.world, var2, var20);
            if (var39 > -999.0F) {
                var38 = this.getSprite(var1, Direction.NORTH, var21);
            }

            var22 -= var36;
            var24 -= var36;
            var26 -= var36;
            var28 -= var36;
            double var40;
            double var42;
            double var44;
            double var46;
            double var48;
            double var50;
            double var52;
            double var54;
            if (var39 < -999.0F) {
                var40 = var38.getU(0.0);
                var48 = var38.getV(0.0);
                var42 = var40;
                var50 = var38.getV(16.0);
                var44 = var38.getU(16.0);
                var52 = var50;
                var46 = var44;
                var54 = var48;
            } else {
                float var56 = MathHelper.sin(var39) * 0.25F;
                float var57 = MathHelper.cos(var39) * 0.25F;
                float var58 = 8.0F;
                var40 = var38.getU(8.0F + (-var57 - var56) * 16.0F);
                var48 = var38.getV(8.0F + (-var57 + var56) * 16.0F);
                var42 = var38.getU(8.0F + (-var57 + var56) * 16.0F);
                var50 = var38.getV(8.0F + (var57 + var56) * 16.0F);
                var44 = var38.getU(8.0F + (var57 + var56) * 16.0F);
                var52 = var38.getV(8.0F + (var57 - var56) * 16.0F);
                var46 = var38.getU(8.0F + (var57 - var56) * 16.0F);
                var54 = var38.getV(8.0F + (-var57 - var56) * 16.0F);
            }

            var3.brightness(var1.getLightColor(this.world, var2));
            var3.color(var13 * var5, var13 * var6, var13 * var7);
            var3.vertex(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var3.vertex(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
            var3.vertex(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var3.vertex(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var3.vertex(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var3.vertex(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var3.vertex(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var3.vertex(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
        }

        if (this.renderFaceAlways || var9) {
            var3.brightness(var1.getLightColor(this.world, var2.down()));
            var3.color(var12, var12, var12);
            this.tesselateFace(var30, var32 + var36, var34, this.getSprite(var1, Direction.DOWN), Direction.DOWN);
            var11 = true;
        }

        for (int var61 = 0; var61 < 4; var61++) {
            int var62 = 0;
            int var63 = 0;
            if (var61 == 0) {
                var63--;
            }

            if (var61 == 1) {
                var63++;
            }

            if (var61 == 2) {
                var62--;
            }

            if (var61 == 3) {
                var62++;
            }

            BlockPos var41 = var2.add(var62, 0, var63);
            Sprite var64 = this.getSprite(var1, Direction.byId(var61 + 2), var21);
            if (this.renderFaceAlways || var10[var61]) {
                double var43;
                double var45;
                double var47;
                double var49;
                double var51;
                double var53;
                if (var61 == 0) {
                    var43 = var22;
                    var45 = var28;
                    var47 = var30;
                    var51 = var30 + 1.0;
                    var49 = var34 + var36;
                    var53 = var34 + var36;
                } else if (var61 == 1) {
                    var43 = var26;
                    var45 = var24;
                    var47 = var30 + 1.0;
                    var51 = var30;
                    var49 = var34 + 1.0 - var36;
                    var53 = var34 + 1.0 - var36;
                } else if (var61 == 2) {
                    var43 = var24;
                    var45 = var22;
                    var47 = var30 + var36;
                    var51 = var30 + var36;
                    var49 = var34 + 1.0;
                    var53 = var34;
                } else {
                    var43 = var28;
                    var45 = var26;
                    var47 = var30 + 1.0 - var36;
                    var51 = var30 + 1.0 - var36;
                    var49 = var34;
                    var53 = var34 + 1.0;
                }

                var11 = true;
                float var55 = var64.getU(0.0);
                float var65 = var64.getU(8.0);
                float var66 = var64.getV((1.0 - var43) * 16.0 * 0.5);
                float var67 = var64.getV((1.0 - var45) * 16.0 * 0.5);
                float var59 = var64.getV(8.0);
                var3.brightness(var1.getLightColor(this.world, var41));
                float var60 = 1.0F;
                var60 *= var61 < 2 ? var14 : var15;
                var3.color(var13 * var60 * var5, var13 * var60 * var6, var13 * var60 * var7);
                var3.vertex(var47, var32 + var43, var49, var55, var66);
                var3.vertex(var51, var32 + var45, var53, var65, var67);
                var3.vertex(var51, var32 + 0.0, var53, var65, var59);
                var3.vertex(var47, var32 + 0.0, var49, var55, var59);
                var3.vertex(var47, var32 + 0.0, var49, var55, var59);
                var3.vertex(var51, var32 + 0.0, var53, var65, var59);
                var3.vertex(var51, var32 + var45, var53, var65, var67);
                var3.vertex(var47, var32 + var43, var49, var55, var66);
            }
        }

        this.minY = var16;
        this.maxY = var18;
        return var11;
    }

    private float getLiquidHeight(BlockPos var1, Material var2) {
        int var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var1.add(-(var5 & 1), 0, -(var5 >> 1 & 1));
            if (this.world.getBlock(var6.up()).getMaterial() == var2) {
                return 1.0F;
            }

            Material var7 = this.world.getBlock(var6).getMaterial();
            if (var7 == var2) {
                int var8 = this.world.getBlockMetadata(var6);
                if (var8 >= 8 || var8 == 0) {
                    var4 += LiquidBlock.getHeightLoss(var8) * 10.0F;
                    var3 += 10;
                }

                var4 += LiquidBlock.getHeightLoss(var8);
                var3++;
            } else if (!var7.isSolid()) {
                var4++;
                var3++;
            }
        }

        return 1.0F - var4 / var3;
    }
}

