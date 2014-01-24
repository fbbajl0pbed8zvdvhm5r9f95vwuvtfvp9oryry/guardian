package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BrewingStandRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateBrewingStand((BrewingStandBlock)var1, var2);
    }

    private boolean tesselateBrewingStand(BrewingStandBlock var1, BlockPos var2) {
        this.prepare(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.tesselateBlock(var1, var2);
        this.setForcedSprite(var1.getBaseSprite());
        this.renderFaceAlways = true;
        this.prepare(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.tesselateBlock(var1, var2);
        this.prepare(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.tesselateBlock(var1, var2);
        this.prepare(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = false;
        this.clearForcedSprite();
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
        Sprite var35 = this.getSprite(var1, Direction.DOWN, 0);
        if (this.hasForcedSprite()) {
            var35 = this.forcedSprite;
        }

        double var36 = var35.getVMin();
        double var11 = var35.getVMax();
        int var13 = this.world.getBlockMetadata(var2);

        for (int var14 = 0; var14 < 3; var14++) {
            double var15 = var14 * Math.PI * 2.0 / 3.0 + (Math.PI / 2);
            double var17 = var35.getU(8.0);
            double var19 = var35.getUMax();
            if ((var13 & 1 << var14) != 0) {
                var19 = var35.getUMin();
            }

            double var21 = var2.getX();
            double var23 = var2.getY();
            double var25 = var2.getZ();
            double var27 = var21 + 0.5;
            double var29 = var21 + 0.5 + Math.sin(var15) * 8.0 / 16.0;
            double var31 = var25 + 0.5;
            double var33 = var25 + 0.5 + Math.cos(var15) * 8.0 / 16.0;
            var3.vertex(var27, var23 + 1.0, var31, var17, var36);
            var3.vertex(var27, var23 + 0.0, var31, var17, var11);
            var3.vertex(var29, var23 + 0.0, var33, var19, var11);
            var3.vertex(var29, var23 + 1.0, var33, var19, var36);
            var3.vertex(var29, var23 + 1.0, var33, var19, var36);
            var3.vertex(var29, var23 + 0.0, var33, var19, var11);
            var3.vertex(var27, var23 + 0.0, var31, var17, var11);
            var3.vertex(var27, var23 + 1.0, var31, var17, var36);
        }

        var1.resetShape();
        return true;
    }
}

