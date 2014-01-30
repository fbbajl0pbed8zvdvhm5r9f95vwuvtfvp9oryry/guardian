package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BedRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateBed((BedBlock)var1, var2);
    }

    private boolean tesselateBed(BedBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = HorizontalFacingBlock.getFacing(var4);
        boolean var6 = BedBlock.isHeadOfBed(var4);
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        float var11 = var8;
        float var12 = var8;
        float var13 = var8;
        float var14 = var7;
        float var15 = var9;
        float var16 = var10;
        float var17 = var7;
        float var18 = var9;
        float var19 = var10;
        float var20 = var7;
        float var21 = var9;
        float var22 = var10;
        int var23 = var1.getLightColor(this.world, var2);
        var3.brightness(var23);
        var3.color(var14, var17, var20);
        Sprite var24 = this.getSprite(var1, this.world, var2, Direction.DOWN);
        double var25 = var24.getUMin();
        double var27 = var24.getUMax();
        double var29 = var24.getVMin();
        double var31 = var24.getVMax();
        double var33 = var2.getX() + this.minX;
        double var35 = var2.getX() + this.maxX;
        double var37 = var2.getY() + this.minY + 0.1875;
        double var39 = var2.getZ() + this.minZ;
        double var41 = var2.getZ() + this.maxZ;
        var3.vertex(var33, var37, var41, var25, var31);
        var3.vertex(var33, var37, var39, var25, var29);
        var3.vertex(var35, var37, var39, var27, var29);
        var3.vertex(var35, var37, var41, var27, var31);
        var3.brightness(var1.getLightColor(this.world, var2.up()));
        var3.color(var11, var12, var13);
        var24 = this.getSprite(var1, this.world, var2, Direction.UP);
        var25 = var24.getUMin();
        var27 = var24.getUMax();
        var29 = var24.getVMin();
        var31 = var24.getVMax();
        var33 = var25;
        var35 = var27;
        var37 = var29;
        var39 = var29;
        var41 = var25;
        double var43 = var27;
        double var45 = var31;
        double var47 = var31;
        if (var5 == Direction.SOUTH) {
            var35 = var25;
            var37 = var31;
            var41 = var27;
            var47 = var29;
        } else if (var5 == Direction.NORTH) {
            var33 = var27;
            var39 = var31;
            var43 = var25;
            var45 = var29;
        } else if (var5 == Direction.EAST) {
            var33 = var27;
            var39 = var31;
            var43 = var25;
            var45 = var29;
            var35 = var25;
            var37 = var31;
            var41 = var27;
            var47 = var29;
        }

        double var49 = var2.getX() + this.minX;
        double var51 = var2.getX() + this.maxX;
        double var53 = var2.getY() + this.maxY;
        double var55 = var2.getZ() + this.minZ;
        double var57 = var2.getZ() + this.maxZ;
        var3.vertex(var51, var53, var57, var41, var45);
        var3.vertex(var51, var53, var55, var33, var37);
        var3.vertex(var49, var53, var55, var35, var39);
        var3.vertex(var49, var53, var57, var43, var47);
        Direction var59 = var5;
        if (var6) {
            var59 = var5.getOpposite();
        }

        Direction var60 = Direction.WEST;
        switch (var5) {
            case NORTH:
            default:
                break;
            case SOUTH:
                var60 = Direction.EAST;
                break;
            case EAST:
                var60 = Direction.NORTH;
                break;
            case WEST:
                var60 = Direction.SOUTH;
        }

        if (var59 != Direction.NORTH && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH))) {
            var3.brightness(this.minZ > 0.0 ? var23 : var1.getLightColor(this.world, var2.north()));
            var3.color(var15, var18, var21);
            this.renderFlipped = var60 == Direction.NORTH;
            this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.NORTH), Direction.NORTH);
        }

        if (var59 != Direction.SOUTH && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH))) {
            var3.brightness(this.maxZ < 1.0 ? var23 : var1.getLightColor(this.world, var2.south()));
            var3.color(var15, var18, var21);
            this.renderFlipped = var60 == Direction.SOUTH;
            this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.SOUTH), Direction.SOUTH);
        }

        if (var59 != Direction.WEST && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST))) {
            var3.brightness(this.minZ > 0.0 ? var23 : var1.getLightColor(this.world, var2.west()));
            var3.color(var16, var19, var22);
            this.renderFlipped = var60 == Direction.WEST;
            this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.WEST), Direction.WEST);
        }

        if (var59 != Direction.EAST && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST))) {
            var3.brightness(this.maxZ < 1.0 ? var23 : var1.getLightColor(this.world, var2.east()));
            var3.color(var16, var19, var22);
            this.renderFlipped = var60 == Direction.EAST;
            this.tesselateFace(var2, this.getSprite(var1, this.world, var2, Direction.EAST), Direction.EAST);
        }

        this.renderFlipped = false;
        return true;
    }
}

