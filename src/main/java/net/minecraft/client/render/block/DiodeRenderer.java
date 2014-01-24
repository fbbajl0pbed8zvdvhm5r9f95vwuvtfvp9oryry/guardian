package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DiodeBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class DiodeRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateDiode((DiodeBlock)var1, var2);
    }

    protected boolean tesselateDiode(DiodeBlock var1, BlockPos var2) {
        this.tesselateDiodeBase(var1, var2, Direction.byIdHorizontal(this.world.getBlockMetadata(var2) & 3));
        return true;
    }

    protected void tesselateDiodeBase(DiodeBlock var1, BlockPos var2, Direction var3) {
        this.tesselateBlock(var1, var2);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        var4.color(1.0F, 1.0F, 1.0F);
        int var5 = this.world.getBlockMetadata(var2);
        Sprite var6 = this.getSprite(var1, Direction.UP, var5);
        double var7 = var6.getUMin();
        double var9 = var6.getUMax();
        double var11 = var6.getVMin();
        double var13 = var6.getVMax();
        double var15 = var2.getX();
        double var17 = var2.getY();
        double var19 = var2.getZ();
        double var21 = 0.125;
        double var23 = var15 + 1.0;
        double var25 = var15 + 1.0;
        double var27 = var15 + 0.0;
        double var29 = var15 + 0.0;
        double var31 = var19 + 0.0;
        double var33 = var19 + 1.0;
        double var35 = var19 + 1.0;
        double var37 = var19 + 0.0;
        double var39 = var17 + var21;
        if (var3 == Direction.NORTH) {
            var23 = var25 = var15 + 0.0;
            var27 = var29 = var15 + 1.0;
            var31 = var37 = var19 + 1.0;
            var33 = var35 = var19 + 0.0;
        } else if (var3 == Direction.EAST) {
            var23 = var29 = var15 + 0.0;
            var25 = var27 = var15 + 1.0;
            var31 = var33 = var19 + 0.0;
            var35 = var37 = var19 + 1.0;
        } else if (var3 == Direction.WEST) {
            var23 = var29 = var15 + 1.0;
            var25 = var27 = var15 + 0.0;
            var31 = var33 = var19 + 1.0;
            var35 = var37 = var19 + 0.0;
        }

        var4.vertex(var29, var39, var37, var7, var11);
        var4.vertex(var27, var39, var35, var7, var13);
        var4.vertex(var25, var39, var33, var9, var13);
        var4.vertex(var23, var39, var31, var9, var11);
    }
}

