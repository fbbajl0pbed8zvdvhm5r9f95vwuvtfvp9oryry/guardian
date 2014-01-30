package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FenceGateRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateFenceGate((FenceGateBlock)var1, var2);
    }

    public boolean tesselateFenceGate(FenceGateBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        boolean var4 = FenceGateBlock.isOpen(var3);
        Direction var5 = HorizontalFacingBlock.getFacing(var3);
        float var6 = 0.375F;
        float var7 = 0.5625F;
        float var8 = 0.75F;
        float var9 = 0.9375F;
        float var10 = 0.3125F;
        float var11 = 1.0F;
        if ((var5 == Direction.NORTH || var5 == Direction.SOUTH)
                && this.world.getBlock(var2.west()) == Blocks.COBBLESTONE_WALL
                && this.world.getBlock(var2.east()) == Blocks.COBBLESTONE_WALL
            || (var5 == Direction.EAST || var5 == Direction.WEST)
                && this.world.getBlock(var2.north()) == Blocks.COBBLESTONE_WALL
                && this.world.getBlock(var2.south()) == Blocks.COBBLESTONE_WALL) {
            var6 -= 0.1875F;
            var7 -= 0.1875F;
            var8 -= 0.1875F;
            var9 -= 0.1875F;
            var10 -= 0.1875F;
            var11 -= 0.1875F;
        }

        this.renderFaceAlways = true;
        if (var5 != Direction.EAST && var5 != Direction.WEST) {
            float var19 = 0.0F;
            float var30 = 0.125F;
            float var42 = 0.4375F;
            float var53 = 0.5625F;
            this.prepare(var19, var10, var42, var30, var11, var53);
            this.tesselateBlock(var1, var2);
            var19 = 0.875F;
            var30 = 1.0F;
            this.prepare(var19, var10, var42, var30, var11, var53);
            this.tesselateBlock(var1, var2);
        } else {
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
            float var12 = 0.4375F;
            float var13 = 0.5625F;
            float var14 = 0.0F;
            float var15 = 0.125F;
            this.prepare(var12, var10, var14, var13, var11, var15);
            this.tesselateBlock(var1, var2);
            var14 = 0.875F;
            var15 = 1.0F;
            this.prepare(var12, var10, var14, var13, var11, var15);
            this.tesselateBlock(var1, var2);
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        }

        if (var4) {
            if (var5 == Direction.NORTH || var5 == Direction.SOUTH) {
                this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
            }

            if (var5 == Direction.EAST) {
                float var21 = 0.0F;
                float var32 = 0.125F;
                float var43 = 0.875F;
                float var54 = 1.0F;
                float var16 = 0.5625F;
                float var17 = 0.8125F;
                float var18 = 0.9375F;
                this.prepare(0.8125, var6, 0.0, 0.9375, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.8125, var6, 0.875, 0.9375, var9, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var6, 0.0, 0.8125, var7, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var6, 0.875, 0.8125, var7, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var8, 0.0, 0.8125, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var8, 0.875, 0.8125, var9, 1.0);
                this.tesselateBlock(var1, var2);
            } else if (var5 == Direction.WEST) {
                float var22 = 0.0F;
                float var33 = 0.125F;
                float var44 = 0.875F;
                float var55 = 1.0F;
                float var63 = 0.0625F;
                float var66 = 0.1875F;
                float var69 = 0.4375F;
                this.prepare(0.0625, var6, 0.0, 0.1875, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0625, var6, 0.875, 0.1875, var9, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var6, 0.0, 0.4375, var7, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var6, 0.875, 0.4375, var7, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var8, 0.0, 0.4375, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var8, 0.875, 0.4375, var9, 1.0);
                this.tesselateBlock(var1, var2);
            } else if (var5 == Direction.SOUTH) {
                float var23 = 0.0F;
                float var34 = 0.125F;
                float var45 = 0.875F;
                float var56 = 1.0F;
                float var64 = 0.5625F;
                float var67 = 0.8125F;
                float var70 = 0.9375F;
                this.prepare(0.0, var6, 0.8125, 0.125, var9, 0.9375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.8125, 1.0, var9, 0.9375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var6, 0.5625, 0.125, var7, 0.8125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.5625, 1.0, var7, 0.8125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var8, 0.5625, 0.125, var9, 0.8125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var8, 0.5625, 1.0, var9, 0.8125);
                this.tesselateBlock(var1, var2);
            } else if (var5 == Direction.NORTH) {
                float var24 = 0.0F;
                float var35 = 0.125F;
                float var46 = 0.875F;
                float var57 = 1.0F;
                float var65 = 0.0625F;
                float var68 = 0.1875F;
                float var71 = 0.4375F;
                this.prepare(0.0, var6, 0.0625, 0.125, var9, 0.1875);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.0625, 1.0, var9, 0.1875);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var6, 0.1875, 0.125, var7, 0.4375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.1875, 1.0, var7, 0.4375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var8, 0.1875, 0.125, var9, 0.4375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var8, 0.1875, 1.0, var9, 0.4375);
                this.tesselateBlock(var1, var2);
            }
        } else if (var5 != Direction.EAST && var5 != Direction.WEST) {
            float var26 = 0.375F;
            float var37 = 0.5F;
            float var51 = 0.4375F;
            float var62 = 0.5625F;
            this.prepare(var26, var6, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
            var26 = 0.5F;
            var37 = 0.625F;
            this.prepare(var26, var6, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
            var26 = 0.625F;
            var37 = 0.875F;
            this.prepare(var26, var6, var51, var37, var7, var62);
            this.tesselateBlock(var1, var2);
            this.prepare(var26, var8, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
            var26 = 0.125F;
            var37 = 0.375F;
            this.prepare(var26, var6, var51, var37, var7, var62);
            this.tesselateBlock(var1, var2);
            this.prepare(var26, var8, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
        } else {
            this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
            float var25 = 0.4375F;
            float var36 = 0.5625F;
            float var47 = 0.375F;
            float var58 = 0.5F;
            this.prepare(var25, var6, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
            var47 = 0.5F;
            var58 = 0.625F;
            this.prepare(var25, var6, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
            var47 = 0.625F;
            var58 = 0.875F;
            this.prepare(var25, var6, var47, var36, var7, var58);
            this.tesselateBlock(var1, var2);
            this.prepare(var25, var8, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
            var47 = 0.125F;
            var58 = 0.375F;
            this.prepare(var25, var6, var47, var36, var7, var58);
            this.tesselateBlock(var1, var2);
            this.prepare(var25, var8, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
        }

        this.renderFaceAlways = false;
        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;

        for (int var5 = 0; var5 < 3; var5++) {
            float var6 = 0.0625F;
            if (var5 == 0) {
                this.prepare(0.5F - var6, 0.3F, 0.0, 0.5F + var6, 1.0, var6 * 2.0F);
            }

            if (var5 == 1) {
                this.prepare(0.5F - var6, 0.3F, 1.0F - var6 * 2.0F, 0.5F + var6, 1.0, 1.0);
            }

            var6 = 0.0625F;
            if (var5 == 2) {
                this.prepare(0.5F - var6, 0.5, 0.0, 0.5F + var6, 1.0F - var6, 1.0);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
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
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH), Direction.NORTH);
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH), Direction.SOUTH);
            var4.end();
            var4.begin();
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST), Direction.WEST);
            var4.end();
            var4.begin();
            var4.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST), Direction.EAST);
            var4.end();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }
    }
}

