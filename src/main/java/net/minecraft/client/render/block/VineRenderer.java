package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.VineBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class VineRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateVine((VineBlock)var1, var2);
    }

    public boolean tesselateVine(VineBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        int var5 = var1.getColor(this.world, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        var3.color(var6, var7, var8);
        double var22 = var2.getX();
        double var23 = var2.getY();
        double var9 = var2.getZ();
        double var11 = var4.getUMin();
        double var13 = var4.getVMin();
        double var15 = var4.getUMax();
        double var17 = var4.getVMax();
        double var19 = 0.05F;
        int var21 = this.world.getBlockMetadata(var2);
        if ((var21 & VineBlock.WEST_METADATA) != 0) {
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 1.0, var11, var13);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 1.0, var11, var17);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 0.0, var15, var17);
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 0.0, var15, var13);
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 0.0, var15, var13);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 0.0, var15, var17);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 1.0, var11, var17);
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 1.0, var11, var13);
        }

        if ((var21 & VineBlock.EAST_METADATA) != 0) {
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 1.0, var15, var17);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 1.0, var15, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 0.0, var11, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 0.0, var11, var17);
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 0.0, var11, var17);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 0.0, var11, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 1.0, var15, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 1.0, var15, var17);
        }

        if ((var21 & VineBlock.NORTH_METADATA) != 0) {
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + var19, var15, var17);
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + var19, var15, var13);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + var19, var11, var13);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + var19, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + var19, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + var19, var11, var13);
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + var19, var15, var13);
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + var19, var15, var17);
        }

        if ((var21 & VineBlock.SOUTH_METADATA) != 0) {
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + 1.0 - var19, var11, var13);
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + 1.0 - var19, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + 1.0 - var19, var15, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + 1.0 - var19, var15, var13);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + 1.0 - var19, var15, var13);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + 1.0 - var19, var15, var17);
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + 1.0 - var19, var11, var17);
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + 1.0 - var19, var11, var13);
        }

        if (this.world.getBlock(var2.up()).blocksAmbientLight()) {
            var3.vertex(var22 + 1.0, var23 + 1.0 - var19, var9 + 0.0, var11, var13);
            var3.vertex(var22 + 1.0, var23 + 1.0 - var19, var9 + 1.0, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0 - var19, var9 + 1.0, var15, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0 - var19, var9 + 0.0, var15, var13);
        }

        return true;
    }
}

