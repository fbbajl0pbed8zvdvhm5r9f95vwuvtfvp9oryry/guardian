package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LadderBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class LadderRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateLadder((LadderBlock)var1, var2);
    }

    public boolean tesselateLadder(LadderBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var5 = var4.getUMin();
        double var7 = var4.getVMin();
        double var9 = var4.getUMax();
        double var11 = var4.getVMax();
        double var13 = var2.getX();
        double var15 = var2.getY();
        double var17 = var2.getZ();
        int var19 = this.world.getBlockMetadata(var2);
        double var20 = 0.0;
        double var22 = 0.05F;
        if (var19 == 5) {
            var3.vertex(var13 + var22, var15 + 1.0 + var20, var17 + 1.0 + var20, var5, var7);
            var3.vertex(var13 + var22, var15 + 0.0 - var20, var17 + 1.0 + var20, var5, var11);
            var3.vertex(var13 + var22, var15 + 0.0 - var20, var17 + 0.0 - var20, var9, var11);
            var3.vertex(var13 + var22, var15 + 1.0 + var20, var17 + 0.0 - var20, var9, var7);
        }

        if (var19 == 4) {
            var3.vertex(var13 + 1.0 - var22, var15 + 0.0 - var20, var17 + 1.0 + var20, var9, var11);
            var3.vertex(var13 + 1.0 - var22, var15 + 1.0 + var20, var17 + 1.0 + var20, var9, var7);
            var3.vertex(var13 + 1.0 - var22, var15 + 1.0 + var20, var17 + 0.0 - var20, var5, var7);
            var3.vertex(var13 + 1.0 - var22, var15 + 0.0 - var20, var17 + 0.0 - var20, var5, var11);
        }

        if (var19 == 3) {
            var3.vertex(var13 + 1.0 + var20, var15 + 0.0 - var20, var17 + var22, var9, var11);
            var3.vertex(var13 + 1.0 + var20, var15 + 1.0 + var20, var17 + var22, var9, var7);
            var3.vertex(var13 + 0.0 - var20, var15 + 1.0 + var20, var17 + var22, var5, var7);
            var3.vertex(var13 + 0.0 - var20, var15 + 0.0 - var20, var17 + var22, var5, var11);
        }

        if (var19 == 2) {
            var3.vertex(var13 + 1.0 + var20, var15 + 1.0 + var20, var17 + 1.0 - var22, var5, var7);
            var3.vertex(var13 + 1.0 + var20, var15 + 0.0 - var20, var17 + 1.0 - var22, var5, var11);
            var3.vertex(var13 + 0.0 - var20, var15 + 0.0 - var20, var17 + 1.0 - var22, var9, var11);
            var3.vertex(var13 + 0.0 - var20, var15 + 1.0 + var20, var17 + 1.0 - var22, var9, var7);
        }

        return true;
    }
}

