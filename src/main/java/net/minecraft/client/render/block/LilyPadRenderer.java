package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LilyPadBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class LilyPadRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateLilyPad((LilyPadBlock)var1, var2);
    }

    public boolean tesselateLilyPad(LilyPadBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.UP);
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        float var5 = 0.015625F;
        double var6 = var4.getUMin();
        double var8 = var4.getVMin();
        double var10 = var4.getUMax();
        double var12 = var4.getVMax();
        int var14 = var2.getX();
        int var15 = var2.getY();
        int var16 = var2.getZ();
        long var17 = var14 * 3129871 ^ var16 * 116129781L ^ var15;
        var17 = var17 * var17 * 42317861L + var17 * 11L;
        int var19 = (int)(var17 >> 16 & 3L);
        var3.brightness(var1.getLightColor(this.world, var2));
        float var20 = var14 + 0.5F;
        float var21 = var16 + 0.5F;
        float var22 = (var19 & 1) * 0.5F * (1 - var19 / 2 % 2 * 2);
        float var23 = (var19 + 1 & 1) * 0.5F * (1 - (var19 + 1) / 2 % 2 * 2);
        var3.color(var1.getColor());
        var3.vertex(var20 + var22 - var23, var15 + var5, var21 + var22 + var23, var6, var8);
        var3.vertex(var20 + var22 + var23, var15 + var5, var21 - var22 + var23, var10, var8);
        var3.vertex(var20 - var22 + var23, var15 + var5, var21 - var22 - var23, var10, var12);
        var3.vertex(var20 - var22 - var23, var15 + var5, var21 + var22 - var23, var6, var12);
        var3.color((var1.getColor() & 16711422) >> 1);
        var3.vertex(var20 - var22 - var23, var15 + var5, var21 + var22 - var23, var6, var12);
        var3.vertex(var20 - var22 + var23, var15 + var5, var21 - var22 - var23, var10, var12);
        var3.vertex(var20 + var22 + var23, var15 + var5, var21 - var22 + var23, var10, var8);
        var3.vertex(var20 + var22 - var23, var15 + var5, var21 + var22 + var23, var6, var8);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        var1.resetShape();
        var4.end();
    }
}

