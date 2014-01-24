package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CocoaRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateCocoa((CocoaBlock)var1, var2);
    }

    private boolean tesselateCocoa(CocoaBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = HorizontalFacingBlock.getFacing(var4);
        int var6 = CocoaBlock.getNextGrowthStage(var4);
        Sprite var7 = var1.setSprite(var6);
        int var8 = 4 + var6 * 2;
        int var9 = 5 + var6 * 2;
        double var10 = 15.0 - var8;
        double var12 = 15.0;
        double var14 = 4.0;
        double var16 = 4.0 + var9;
        double var18 = var7.getU(var10);
        double var20 = var7.getU(var12);
        double var22 = var7.getV(var14);
        double var24 = var7.getV(var16);
        double var26 = 0.0;
        double var28 = 0.0;
        switch (var5) {
            case NORTH:
                var26 = 8.0 - var8 / 2;
                var28 = 1.0;
                break;
            case SOUTH:
                var26 = 8.0 - var8 / 2;
                var28 = 15.0 - var8;
                break;
            case EAST:
                var26 = 15.0 - var8;
                var28 = 8.0 - var8 / 2;
                break;
            case WEST:
                var26 = 1.0;
                var28 = 8.0 - var8 / 2;
        }

        double var30 = var2.getX();
        double var32 = var2.getY();
        double var34 = var2.getZ();
        double var36 = var30 + var26 / 16.0;
        double var38 = var30 + (var26 + var8) / 16.0;
        double var40 = var32 + (12.0 - var9) / 16.0;
        double var42 = var32 + 0.75;
        double var44 = var34 + var28 / 16.0;
        double var46 = var34 + (var28 + var8) / 16.0;
        var3.vertex(var36, var40, var44, var18, var24);
        var3.vertex(var36, var40, var46, var20, var24);
        var3.vertex(var36, var42, var46, var20, var22);
        var3.vertex(var36, var42, var44, var18, var22);
        var3.vertex(var38, var40, var46, var18, var24);
        var3.vertex(var38, var40, var44, var20, var24);
        var3.vertex(var38, var42, var44, var20, var22);
        var3.vertex(var38, var42, var46, var18, var22);
        var3.vertex(var38, var40, var44, var18, var24);
        var3.vertex(var36, var40, var44, var20, var24);
        var3.vertex(var36, var42, var44, var20, var22);
        var3.vertex(var38, var42, var44, var18, var22);
        var3.vertex(var36, var40, var46, var18, var24);
        var3.vertex(var38, var40, var46, var20, var24);
        var3.vertex(var38, var42, var46, var20, var22);
        var3.vertex(var36, var42, var46, var18, var22);
        int var48 = var8;
        if (var6 >= 2) {
            var48--;
        }

        var18 = var7.getUMin();
        var20 = var7.getU(var48);
        var22 = var7.getVMin();
        var24 = var7.getV(var48);
        var3.vertex(var36, var42, var46, var18, var24);
        var3.vertex(var38, var42, var46, var20, var24);
        var3.vertex(var38, var42, var44, var20, var22);
        var3.vertex(var36, var42, var44, var18, var22);
        var3.vertex(var36, var40, var44, var18, var22);
        var3.vertex(var38, var40, var44, var20, var22);
        var3.vertex(var38, var40, var46, var20, var24);
        var3.vertex(var36, var40, var46, var18, var24);
        var18 = var7.getU(12.0);
        var20 = var7.getUMax();
        var22 = var7.getVMin();
        var24 = var7.getV(4.0);
        var26 = 8.0;
        var28 = 0.0;
        switch (var5) {
            case NORTH:
                var26 = 8.0;
                var28 = 0.0;
                break;
            case SOUTH:
                var26 = 8.0;
                var28 = 12.0;
                double var67 = var18;
                var18 = var20;
                var20 = var67;
                break;
            case EAST:
                var26 = 12.0;
                var28 = 8.0;
                double var49 = var18;
                var18 = var20;
                var20 = var49;
                break;
            case WEST:
                var26 = 0.0;
                var28 = 8.0;
        }

        var36 = var30 + var26 / 16.0;
        var38 = var30 + (var26 + 4.0) / 16.0;
        var40 = var32 + 0.75;
        var42 = var32 + 1.0;
        var44 = var34 + var28 / 16.0;
        var46 = var34 + (var28 + 4.0) / 16.0;
        if (var5 == Direction.NORTH || var5 == Direction.SOUTH) {
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var36, var40, var46, var18, var24);
            var3.vertex(var36, var42, var46, var18, var22);
            var3.vertex(var36, var42, var44, var20, var22);
            var3.vertex(var36, var40, var46, var18, var24);
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var36, var42, var44, var20, var22);
            var3.vertex(var36, var42, var46, var18, var22);
        } else if (var5 == Direction.WEST || var5 == Direction.EAST) {
            var3.vertex(var38, var40, var44, var18, var24);
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var36, var42, var44, var20, var22);
            var3.vertex(var38, var42, var44, var18, var22);
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var38, var40, var44, var18, var24);
            var3.vertex(var38, var42, var44, var18, var22);
            var3.vertex(var36, var42, var44, var20, var22);
        }

        return true;
    }
}

