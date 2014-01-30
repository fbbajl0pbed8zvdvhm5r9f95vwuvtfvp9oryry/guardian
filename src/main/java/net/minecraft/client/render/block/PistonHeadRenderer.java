package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class PistonHeadRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselatePistonHead((PistonHeadBlock)var1, var2, true);
    }

    private void tesselatePistonHeadSideX(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Sprite var16 = PistonBaseBlock.getSprites("piston_side");
        if (this.hasForcedSprite()) {
            var16 = this.forcedSprite;
        }

        Tesselator var17 = Tesselator.INSTANCE;
        double var18 = var16.getUMin();
        double var20 = var16.getVMin();
        double var22 = var16.getU(var14);
        double var24 = var16.getV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var1, var7, var9, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var3, var5, var11, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    private void tesselatePistonHeadSideY(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Sprite var16 = PistonBaseBlock.getSprites("piston_side");
        if (this.hasForcedSprite()) {
            var16 = this.forcedSprite;
        }

        Tesselator var17 = Tesselator.INSTANCE;
        double var18 = var16.getUMin();
        double var20 = var16.getVMin();
        double var22 = var16.getU(var14);
        double var24 = var16.getV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var1, var5, var11, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var3, var7, var9, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    private void tesselatePistonHeadSideZ(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Sprite var16 = PistonBaseBlock.getSprites("piston_side");
        if (this.hasForcedSprite()) {
            var16 = this.forcedSprite;
        }

        Tesselator var17 = Tesselator.INSTANCE;
        double var18 = var16.getUMin();
        double var20 = var16.getVMin();
        double var22 = var16.getU(var14);
        double var24 = var16.getV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var3, var5, var9, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var1, var7, var11, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    public void renderPistonHead(Block var1, BlockPos var2, boolean var3) {
        this.renderFaceAlways = true;
        this.tesselatePistonHead((PistonHeadBlock)var1, var2, var3);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonHead(PistonHeadBlock var1, BlockPos var2, boolean var3) {
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = PistonHeadBlock.getFacing(var4);
        float var6 = 0.25F;
        float var7 = 0.375F;
        float var8 = 0.625F;
        float var9 = var3 ? 1.0F : 0.5F;
        double var10 = var3 ? 16.0 : 8.0;
        double var12 = var2.getX();
        double var14 = var2.getY();
        double var16 = var2.getZ();
        if (var5 != null) {
            switch (var5) {
                case DOWN:
                    this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_180;
                    this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_180;
                    this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_180;
                    this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_180;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonHeadSideX(var12 + 0.375, var12 + 0.625, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.625, var16 + 0.625, 0.8F, var10);
                    this.tesselatePistonHeadSideX(var12 + 0.625, var12 + 0.375, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.375, var16 + 0.375, 0.8F, var10);
                    this.tesselatePistonHeadSideX(var12 + 0.375, var12 + 0.375, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.375, var16 + 0.625, 0.6F, var10);
                    this.tesselatePistonHeadSideX(var12 + 0.625, var12 + 0.625, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.625, var16 + 0.375, 0.6F, var10);
                    break;
                case UP:
                    this.prepare(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonHeadSideX(
                        var12 + 0.375, var12 + 0.625, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.625, var16 + 0.625, 0.8F, var10
                    );
                    this.tesselatePistonHeadSideX(
                        var12 + 0.625, var12 + 0.375, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.375, var16 + 0.375, 0.8F, var10
                    );
                    this.tesselatePistonHeadSideX(
                        var12 + 0.375, var12 + 0.375, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.375, var16 + 0.625, 0.6F, var10
                    );
                    this.tesselatePistonHeadSideX(
                        var12 + 0.625, var12 + 0.625, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.625, var16 + 0.375, 0.6F, var10
                    );
                    break;
                case NORTH:
                    this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                    this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonHeadSideY(var12 + 0.375, var12 + 0.375, var14 + 0.625, var14 + 0.375, var16 + 0.25, var16 + 0.25 + var9, 0.6F, var10);
                    this.tesselatePistonHeadSideY(var12 + 0.625, var12 + 0.625, var14 + 0.375, var14 + 0.625, var16 + 0.25, var16 + 0.25 + var9, 0.6F, var10);
                    this.tesselatePistonHeadSideY(var12 + 0.375, var12 + 0.625, var14 + 0.375, var14 + 0.375, var16 + 0.25, var16 + 0.25 + var9, 0.5F, var10);
                    this.tesselatePistonHeadSideY(var12 + 0.625, var12 + 0.375, var14 + 0.625, var14 + 0.625, var16 + 0.25, var16 + 0.25 + var9, 1.0F, var10);
                    break;
                case SOUTH:
                    this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                    this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                    this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_180;
                    this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_180;
                    this.prepare(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonHeadSideY(
                        var12 + 0.375, var12 + 0.375, var14 + 0.625, var14 + 0.375, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.6F, var10
                    );
                    this.tesselatePistonHeadSideY(
                        var12 + 0.625, var12 + 0.625, var14 + 0.375, var14 + 0.625, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.6F, var10
                    );
                    this.tesselatePistonHeadSideY(
                        var12 + 0.375, var12 + 0.625, var14 + 0.375, var14 + 0.375, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.5F, var10
                    );
                    this.tesselatePistonHeadSideY(
                        var12 + 0.625, var12 + 0.375, var14 + 0.625, var14 + 0.625, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 1.0F, var10
                    );
                    break;
                case WEST:
                    this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                    this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                    this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                    this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CW;
                    this.prepare(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonHeadSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.375, var14 + 0.375, var16 + 0.625, var16 + 0.375, 0.5F, var10);
                    this.tesselatePistonHeadSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.625, var14 + 0.625, var16 + 0.375, var16 + 0.625, 1.0F, var10);
                    this.tesselatePistonHeadSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.375, var14 + 0.625, var16 + 0.375, var16 + 0.375, 0.6F, var10);
                    this.tesselatePistonHeadSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.625, var14 + 0.375, var16 + 0.625, var16 + 0.625, 0.6F, var10);
                    break;
                case EAST:
                    this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                    this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                    this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
                    this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                    this.prepare(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonHeadSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.375, var14 + 0.375, var16 + 0.625, var16 + 0.375, 0.5F, var10
                    );
                    this.tesselatePistonHeadSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.625, var14 + 0.625, var16 + 0.375, var16 + 0.625, 1.0F, var10
                    );
                    this.tesselatePistonHeadSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.375, var14 + 0.625, var16 + 0.375, var16 + 0.375, 0.6F, var10
                    );
                    this.tesselatePistonHeadSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.625, var14 + 0.375, var16 + 0.625, var16 + 0.625, 0.6F, var10
                    );
            }
        }

        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }
}

