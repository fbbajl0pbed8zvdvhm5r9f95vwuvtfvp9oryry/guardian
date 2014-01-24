package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeverBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class LeverRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateLever((LeverBlock)var1, var2);
    }

    public boolean tesselateLever(LeverBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        int var4 = var3 & 7;
        boolean var5 = (var3 & 8) > 0;
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = this.hasForcedSprite();
        if (!var7) {
            this.setForcedSprite(this.getTopSprite(Blocks.COBBLESTONE));
        }

        float var8 = 0.25F;
        float var9 = 0.1875F;
        float var10 = 0.1875F;
        if (var4 == 5) {
            this.prepare(0.5F - var9, 0.0, 0.5F - var8, 0.5F + var9, var10, 0.5F + var8);
        } else if (var4 == 6) {
            this.prepare(0.5F - var8, 0.0, 0.5F - var9, 0.5F + var8, var10, 0.5F + var9);
        } else if (var4 == 4) {
            this.prepare(0.5F - var9, 0.5F - var8, 1.0F - var10, 0.5F + var9, 0.5F + var8, 1.0);
        } else if (var4 == 3) {
            this.prepare(0.5F - var9, 0.5F - var8, 0.0, 0.5F + var9, 0.5F + var8, var10);
        } else if (var4 == 2) {
            this.prepare(1.0F - var10, 0.5F - var8, 0.5F - var9, 1.0, 0.5F + var8, 0.5F + var9);
        } else if (var4 == 1) {
            this.prepare(0.0, 0.5F - var8, 0.5F - var9, var10, 0.5F + var8, 0.5F + var9);
        } else if (var4 == 0) {
            this.prepare(0.5F - var8, 1.0F - var10, 0.5F - var9, 0.5F + var8, 1.0, 0.5F + var9);
        } else if (var4 == 7) {
            this.prepare(0.5F - var9, 1.0F - var10, 0.5F - var8, 0.5F + var9, 1.0, 0.5F + var8);
        }

        this.tesselateBlock(var1, var2);
        if (!var7) {
            this.clearForcedSprite();
        }

        var6.brightness(var1.getLightColor(this.world, var2));
        var6.color(1.0F, 1.0F, 1.0F);
        Sprite var11 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var11 = this.forcedSprite;
        }

        double var12 = var11.getUMin();
        double var14 = var11.getVMin();
        double var16 = var11.getUMax();
        double var18 = var11.getVMax();
        Vec3d[] var20 = new Vec3d[8];
        float var21 = 0.0625F;
        float var22 = 0.0625F;
        float var23 = 0.625F;
        var20[0] = new Vec3d(-var21, 0.0, -var22);
        var20[1] = new Vec3d(var21, 0.0, -var22);
        var20[2] = new Vec3d(var21, 0.0, var22);
        var20[3] = new Vec3d(-var21, 0.0, var22);
        var20[4] = new Vec3d(-var21, var23, -var22);
        var20[5] = new Vec3d(var21, var23, -var22);
        var20[6] = new Vec3d(var21, var23, var22);
        var20[7] = new Vec3d(-var21, var23, var22);
        double var24 = var2.getX();
        double var26 = var2.getY();
        double var28 = var2.getZ();

        for (int var30 = 0; var30 < 8; var30++) {
            if (var5) {
                var20[var30] = var20[var30].subtract(0.0, 0.0, 0.0625);
                var20[var30] = var20[var30].rotateX((float) Math.PI * 2.0F / 9.0F);
            } else {
                var20[var30] = var20[var30].add(0.0, 0.0, 0.0625);
                var20[var30] = var20[var30].rotateX((float) -Math.PI * 2.0F / 9.0F);
            }

            if (var4 == 0 || var4 == 7) {
                var20[var30] = var20[var30].rotateZ((float) Math.PI);
            }

            if (var4 == 6 || var4 == 0) {
                var20[var30] = var20[var30].rotateY((float) (Math.PI / 2));
            }

            if (var4 > 0 && var4 < 5) {
                var20[var30] = var20[var30].subtract(0.0, 0.375, 0.0);
                var20[var30] = var20[var30].rotateX((float) (Math.PI / 2));
                if (var4 == 4) {
                    var20[var30] = var20[var30].rotateY(0.0F);
                }

                if (var4 == 3) {
                    var20[var30] = var20[var30].rotateY((float) Math.PI);
                }

                if (var4 == 2) {
                    var20[var30] = var20[var30].rotateY((float) (Math.PI / 2));
                }

                if (var4 == 1) {
                    var20[var30] = var20[var30].rotateY((float) (-Math.PI / 2));
                }

                var20[var30] = var20[var30].add(var24 + 0.5, var26 + 0.5, var28 + 0.5);
            } else if (var4 != 0 && var4 != 7) {
                var20[var30] = var20[var30].add(var24 + 0.5, var26 + 0.125, var28 + 0.5);
            } else {
                var20[var30] = var20[var30].add(var24 + 0.5, var26 + 0.875, var28 + 0.5);
            }
        }

        Vec3d var35 = null;
        Vec3d var31 = null;
        Vec3d var32 = null;
        Vec3d var33 = null;

        for (int var34 = 0; var34 < 6; var34++) {
            if (var34 == 0) {
                var12 = var11.getU(7.0);
                var14 = var11.getV(6.0);
                var16 = var11.getU(9.0);
                var18 = var11.getV(8.0);
            } else if (var34 == 2) {
                var12 = var11.getU(7.0);
                var14 = var11.getV(6.0);
                var16 = var11.getU(9.0);
                var18 = var11.getVMax();
            }

            if (var34 == 0) {
                var35 = var20[0];
                var31 = var20[1];
                var32 = var20[2];
                var33 = var20[3];
            } else if (var34 == 1) {
                var35 = var20[7];
                var31 = var20[6];
                var32 = var20[5];
                var33 = var20[4];
            } else if (var34 == 2) {
                var35 = var20[1];
                var31 = var20[0];
                var32 = var20[4];
                var33 = var20[5];
            } else if (var34 == 3) {
                var35 = var20[2];
                var31 = var20[1];
                var32 = var20[5];
                var33 = var20[6];
            } else if (var34 == 4) {
                var35 = var20[3];
                var31 = var20[2];
                var32 = var20[6];
                var33 = var20[7];
            } else if (var34 == 5) {
                var35 = var20[0];
                var31 = var20[3];
                var32 = var20[7];
                var33 = var20[4];
            }

            var6.vertex(var35.x, var35.y, var35.z, var12, var18);
            var6.vertex(var31.x, var31.y, var31.z, var16, var18);
            var6.vertex(var32.x, var32.y, var32.z, var16, var14);
            var6.vertex(var33.x, var33.y, var33.z, var12, var14);
        }

        return true;
    }
}

