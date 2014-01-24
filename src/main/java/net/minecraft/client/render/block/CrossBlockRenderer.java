package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CrossBlockRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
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
        int var19 = var2.getX();
        int var20 = var2.getY();
        int var21 = var2.getZ();
        double var11 = var19;
        double var13 = var20;
        double var15 = var21;
        if (var1 == Blocks.TALLGRASS) {
            long var17 = var19 * 3129871 ^ var21 * 116129781L ^ var20;
            var17 = var17 * var17 * 42317861L + var17 * 11L;
            var11 += ((float)(var17 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var13 += ((float)(var17 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            var15 += ((float)(var17 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
        } else if (var1 == Blocks.RED_FLOWER || var1 == Blocks.YELLOW_FLOWER) {
            long var23 = var19 * 3129871 ^ var21 * 116129781L ^ var20;
            var23 = var23 * var23 * 42317861L + var23 * 11L;
            var11 += ((float)(var23 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
            var15 += ((float)(var23 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        }

        Sprite var25 = this.getSprite(var1, Direction.DOWN, this.world.getBlockMetadata(var2));
        this.tesselateCross(var25, var11, var13, var15, 1.0F);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        Sprite var5 = this.getSprite(var1, Direction.DOWN, var2);
        this.tesselateCross(var5, -0.5, -0.5, -0.5, 1.0F);
        var4.end();
    }
}

