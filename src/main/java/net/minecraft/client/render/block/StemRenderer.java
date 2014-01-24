package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StemBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class StemRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateStem((StemBlock)var1, var2);
    }

    private boolean tesselateStem(StemBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        var1.updateShape(this.world, var2);
        int var15 = var1.getConnectDirection(this.world, var2);
        double var16 = var2.getX();
        double var11 = var2.getY();
        double var13 = var2.getZ();
        if (var15 < 0) {
            this.tesselateStem(var1, this.world.getBlockMetadata(var2), this.maxY, var16, var11 - 0.0625, var13);
        } else {
            this.tesselateStem(var1, this.world.getBlockMetadata(var2), 0.5, var16, var11 - 0.0625, var13);
            this.tesselateConnectedStem(var1, this.world.getBlockMetadata(var2), var15, this.maxY, var16, var11 - 0.0625, var13);
        }

        return true;
    }

    private void tesselateStem(Block var1, int var2, double var3, double var5, double var7, double var9) {
        Tesselator var11 = Tesselator.INSTANCE;
        Sprite var12 = this.getSprite(var1, Direction.DOWN, var2);
        if (this.hasForcedSprite()) {
            var12 = this.forcedSprite;
        }

        double var13 = var12.getUMin();
        double var15 = var12.getVMin();
        double var17 = var12.getUMax();
        double var19 = var12.getV(var3 * 16.0);
        double var21 = var5 + 0.5 - 0.45F;
        double var23 = var5 + 0.5 + 0.45F;
        double var25 = var9 + 0.5 - 0.45F;
        double var27 = var9 + 0.5 + 0.45F;
        var11.vertex(var21, var7 + var3, var25, var13, var15);
        var11.vertex(var21, var7 + 0.0, var25, var13, var19);
        var11.vertex(var23, var7 + 0.0, var27, var17, var19);
        var11.vertex(var23, var7 + var3, var27, var17, var15);
        var11.vertex(var23, var7 + var3, var27, var17, var15);
        var11.vertex(var23, var7 + 0.0, var27, var17, var19);
        var11.vertex(var21, var7 + 0.0, var25, var13, var19);
        var11.vertex(var21, var7 + var3, var25, var13, var15);
        var11.vertex(var21, var7 + var3, var27, var13, var15);
        var11.vertex(var21, var7 + 0.0, var27, var13, var19);
        var11.vertex(var23, var7 + 0.0, var25, var17, var19);
        var11.vertex(var23, var7 + var3, var25, var17, var15);
        var11.vertex(var23, var7 + var3, var25, var17, var15);
        var11.vertex(var23, var7 + 0.0, var25, var17, var19);
        var11.vertex(var21, var7 + 0.0, var27, var13, var19);
        var11.vertex(var21, var7 + var3, var27, var13, var15);
    }

    private void tesselateConnectedStem(StemBlock var1, int var2, int var3, double var4, double var6, double var8, double var10) {
        Tesselator var12 = Tesselator.INSTANCE;
        Sprite var13 = var1.getConnectedSprite();
        if (this.hasForcedSprite()) {
            var13 = this.forcedSprite;
        }

        double var14 = var13.getUMin();
        double var16 = var13.getVMin();
        double var18 = var13.getUMax();
        double var20 = var13.getVMax();
        double var22 = var6 + 0.5 - 0.5;
        double var24 = var6 + 0.5 + 0.5;
        double var26 = var10 + 0.5 - 0.5;
        double var28 = var10 + 0.5 + 0.5;
        double var30 = var6 + 0.5;
        double var32 = var10 + 0.5;
        if ((var3 + 1) / 2 % 2 == 1) {
            double var34 = var18;
            var18 = var14;
            var14 = var34;
        }

        if (var3 < 2) {
            var12.vertex(var22, var8 + var4, var32, var14, var16);
            var12.vertex(var22, var8 + 0.0, var32, var14, var20);
            var12.vertex(var24, var8 + 0.0, var32, var18, var20);
            var12.vertex(var24, var8 + var4, var32, var18, var16);
            var12.vertex(var24, var8 + var4, var32, var18, var16);
            var12.vertex(var24, var8 + 0.0, var32, var18, var20);
            var12.vertex(var22, var8 + 0.0, var32, var14, var20);
            var12.vertex(var22, var8 + var4, var32, var14, var16);
        } else {
            var12.vertex(var30, var8 + var4, var28, var14, var16);
            var12.vertex(var30, var8 + 0.0, var28, var14, var20);
            var12.vertex(var30, var8 + 0.0, var26, var18, var20);
            var12.vertex(var30, var8 + var4, var26, var18, var16);
            var12.vertex(var30, var8 + var4, var26, var18, var16);
            var12.vertex(var30, var8 + 0.0, var26, var18, var20);
            var12.vertex(var30, var8 + 0.0, var28, var14, var20);
            var12.vertex(var30, var8 + var4, var28, var14, var16);
        }
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        var1.resetShape();
        this.tesselateStem(var1, var2, this.maxY, -0.5, -0.5, -0.5);
        var4.end();
    }
}

