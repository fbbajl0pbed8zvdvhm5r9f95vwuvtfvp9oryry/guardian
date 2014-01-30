package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CactusRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        int var3 = var1.getColor(this.world, var2);
        float var4 = (var3 >> 16 & 0xFF) / 255.0F;
        float var5 = (var3 >> 8 & 0xFF) / 255.0F;
        float var6 = (var3 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var7 = (var4 * 30.0F + var5 * 59.0F + var6 * 11.0F) / 100.0F;
            float var8 = (var4 * 30.0F + var5 * 70.0F) / 100.0F;
            float var9 = (var4 * 30.0F + var6 * 70.0F) / 100.0F;
            var4 = var7;
            var5 = var8;
            var6 = var9;
        }

        return this.renderCactus(var1, var2, var4, var5, var6);
    }

    public boolean renderCactus(Block var1, BlockPos var2, float var3, float var4, float var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = false;
        float var8 = 0.5F;
        float var9 = 1.0F;
        float var10 = 0.8F;
        float var11 = 0.6F;
        float var12 = var8 * var3;
        float var13 = var9 * var3;
        float var14 = var10 * var3;
        float var15 = var11 * var3;
        float var16 = var8 * var4;
        float var17 = var9 * var4;
        float var18 = var10 * var4;
        float var19 = var11 * var4;
        float var20 = var8 * var5;
        float var21 = var9 * var5;
        float var22 = var10 * var5;
        float var23 = var11 * var5;
        float var24 = 0.0625F;
        int var25 = var1.getLightColor(this.world, var2);
        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            var6.brightness(this.minY > 0.0 ? var25 : var1.getLightColor(this.world, var2.down()));
            var6.color(var12, var16, var20);
            this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.DOWN), Direction.DOWN);
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            var6.brightness(this.maxY < 1.0 ? var25 : var1.getLightColor(this.world, var2.up()));
            var6.color(var13, var17, var21);
            this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.UP), Direction.UP);
        }

        var6.brightness(var25);
        var6.color(var14, var18, var22);
        var6.addOffset(0.0F, 0.0F, var24);
        this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.NORTH), Direction.NORTH);
        var6.addOffset(0.0F, 0.0F, -var24);
        var6.addOffset(0.0F, 0.0F, -var24);
        this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.SOUTH), Direction.SOUTH);
        var6.addOffset(0.0F, 0.0F, var24);
        var6.color(var15, var19, var23);
        var6.addOffset(var24, 0.0F, 0.0F);
        this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.WEST), Direction.WEST);
        var6.addOffset(-var24, 0.0F, 0.0F);
        var6.addOffset(-var24, 0.0F, 0.0F);
        this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.EAST), Direction.EAST);
        var6.addOffset(var24, 0.0F, 0.0F);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var1.resetShape();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        float var5 = 0.0625F;
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN), Direction.DOWN);
        var4.end();
        var4.begin();
        var4.normal(0.0F, 1.0F, 0.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP), Direction.UP);
        var4.end();
        var4.begin();
        var4.normal(0.0F, 0.0F, -1.0F);
        var4.addOffset(0.0F, 0.0F, var5);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH), Direction.NORTH);
        var4.addOffset(0.0F, 0.0F, -var5);
        var4.end();
        var4.begin();
        var4.normal(0.0F, 0.0F, 1.0F);
        var4.addOffset(0.0F, 0.0F, -var5);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH), Direction.SOUTH);
        var4.addOffset(0.0F, 0.0F, var5);
        var4.end();
        var4.begin();
        var4.normal(-1.0F, 0.0F, 0.0F);
        var4.addOffset(var5, 0.0F, 0.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST), Direction.WEST);
        var4.addOffset(-var5, 0.0F, 0.0F);
        var4.end();
        var4.begin();
        var4.normal(1.0F, 0.0F, 0.0F);
        var4.addOffset(-var5, 0.0F, 0.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST), Direction.EAST);
        var4.addOffset(var5, 0.0F, 0.0F);
        var4.end();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}

