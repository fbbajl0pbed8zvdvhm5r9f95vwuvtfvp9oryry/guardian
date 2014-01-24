package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class PlantRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var4 = var2.getX();
        double var6 = var2.getY();
        double var8 = var2.getZ();
        this.renderPlant(var1, this.world.getBlockMetadata(var2), var4, var6 - 0.0625, var8);
        return true;
    }

    private void renderPlant(Block var1, int var2, double var3, double var5, double var7) {
        Tesselator var9 = Tesselator.INSTANCE;
        Sprite var10 = this.getSprite(var1, Direction.DOWN, var2);
        if (this.hasForcedSprite()) {
            var10 = this.forcedSprite;
        }

        double var11 = var10.getUMin();
        double var13 = var10.getVMin();
        double var15 = var10.getUMax();
        double var17 = var10.getVMax();
        double var19 = var3 + 0.5 - 0.25;
        double var21 = var3 + 0.5 + 0.25;
        double var23 = var7 + 0.5 - 0.5;
        double var25 = var7 + 0.5 + 0.5;
        var9.vertex(var19, var5 + 1.0, var23, var11, var13);
        var9.vertex(var19, var5 + 0.0, var23, var11, var17);
        var9.vertex(var19, var5 + 0.0, var25, var15, var17);
        var9.vertex(var19, var5 + 1.0, var25, var15, var13);
        var9.vertex(var19, var5 + 1.0, var25, var11, var13);
        var9.vertex(var19, var5 + 0.0, var25, var11, var17);
        var9.vertex(var19, var5 + 0.0, var23, var15, var17);
        var9.vertex(var19, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var25, var11, var13);
        var9.vertex(var21, var5 + 0.0, var25, var11, var17);
        var9.vertex(var21, var5 + 0.0, var23, var15, var17);
        var9.vertex(var21, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var23, var11, var13);
        var9.vertex(var21, var5 + 0.0, var23, var11, var17);
        var9.vertex(var21, var5 + 0.0, var25, var15, var17);
        var9.vertex(var21, var5 + 1.0, var25, var15, var13);
        var19 = var3 + 0.5 - 0.5;
        var21 = var3 + 0.5 + 0.5;
        var23 = var7 + 0.5 - 0.25;
        var25 = var7 + 0.5 + 0.25;
        var9.vertex(var19, var5 + 1.0, var23, var11, var13);
        var9.vertex(var19, var5 + 0.0, var23, var11, var17);
        var9.vertex(var21, var5 + 0.0, var23, var15, var17);
        var9.vertex(var21, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var23, var11, var13);
        var9.vertex(var21, var5 + 0.0, var23, var11, var17);
        var9.vertex(var19, var5 + 0.0, var23, var15, var17);
        var9.vertex(var19, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var25, var11, var13);
        var9.vertex(var21, var5 + 0.0, var25, var11, var17);
        var9.vertex(var19, var5 + 0.0, var25, var15, var17);
        var9.vertex(var19, var5 + 1.0, var25, var15, var13);
        var9.vertex(var19, var5 + 1.0, var25, var11, var13);
        var9.vertex(var19, var5 + 0.0, var25, var11, var17);
        var9.vertex(var21, var5 + 0.0, var25, var15, var17);
        var9.vertex(var21, var5 + 1.0, var25, var15, var13);
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        this.renderPlant(var1, var2, -0.5, -0.5, -0.5);
        var4.end();
    }
}

