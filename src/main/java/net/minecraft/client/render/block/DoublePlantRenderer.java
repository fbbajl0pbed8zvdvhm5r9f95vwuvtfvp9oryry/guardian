package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class DoublePlantRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateDoublePlant((DoublePlantBlock)var1, var2);
    }

    public boolean tesselateDoublePlant(DoublePlantBlock var1, BlockPos var2) {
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
        int var59 = var2.getX();
        int var60 = var2.getY();
        int var61 = var2.getZ();
        long var11 = var59 * 3129871 ^ var61 * 116129781L;
        var11 = var11 * var11 * 42317861L + var11 * 11L;
        double var13 = var59;
        double var15 = var60;
        double var17 = var61;
        var13 += ((float)(var11 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
        var17 += ((float)(var11 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        int var19 = this.world.getBlockMetadata(var2);
        int var20 = 0;
        boolean var21 = DoublePlantBlock.isBottomHalf(var19);
        if (var21) {
            if (this.world.getBlock(var2.down()) != var1) {
                return false;
            }

            var20 = DoublePlantBlock.getVariant(this.world.getBlockMetadata(var2.down()));
        } else {
            var20 = DoublePlantBlock.getVariant(var19);
        }

        Sprite var22 = var1.getSprite(var21, var20);
        this.tesselateCross(var22, var13, var15, var17, 1.0F);
        if (var21 && var20 == 0) {
            Sprite var23 = var1.sunflowerSprite[0];
            double var24 = Math.cos(var11 * 0.8) * Math.PI * 0.1;
            double var26 = Math.cos(var24);
            double var28 = Math.sin(var24);
            double var30 = var23.getUMin();
            double var32 = var23.getVMin();
            double var34 = var23.getUMax();
            double var36 = var23.getVMax();
            double var38 = 0.3;
            double var40 = -0.05;
            double var42 = 0.5 + 0.3 * var26 - 0.5 * var28;
            double var44 = 0.5 + 0.5 * var26 + 0.3 * var28;
            double var46 = 0.5 + 0.3 * var26 + 0.5 * var28;
            double var48 = 0.5 + -0.5 * var26 + 0.3 * var28;
            double var50 = 0.5 + -0.05 * var26 + 0.5 * var28;
            double var52 = 0.5 + -0.5 * var26 + -0.05 * var28;
            double var54 = 0.5 + -0.05 * var26 - 0.5 * var28;
            double var56 = 0.5 + 0.5 * var26 + -0.05 * var28;
            var3.vertex(var13 + var50, var15 + 1.0, var17 + var52, var30, var36);
            var3.vertex(var13 + var54, var15 + 1.0, var17 + var56, var34, var36);
            var3.vertex(var13 + var42, var15 + 0.0, var17 + var44, var34, var32);
            var3.vertex(var13 + var46, var15 + 0.0, var17 + var48, var30, var32);
            Sprite var58 = var1.sunflowerSprite[1];
            var30 = var58.getUMin();
            var32 = var58.getVMin();
            var34 = var58.getUMax();
            var36 = var58.getVMax();
            var3.vertex(var13 + var54, var15 + 1.0, var17 + var56, var30, var36);
            var3.vertex(var13 + var50, var15 + 1.0, var17 + var52, var34, var36);
            var3.vertex(var13 + var46, var15 + 0.0, var17 + var48, var34, var32);
            var3.vertex(var13 + var42, var15 + 0.0, var17 + var44, var30, var32);
        }

        return true;
    }
}

