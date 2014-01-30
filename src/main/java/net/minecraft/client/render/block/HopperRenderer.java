package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.HopperBlock;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HopperRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateHopper((HopperBlock)var1, var2);
    }

    private boolean tesselateHopper(HopperBlock var1, BlockPos var2) {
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
        return this.tesselateHopper(var1, var2, this.world.getBlockMetadata(var2), false);
    }

    private boolean tesselateHopper(HopperBlock var1, BlockPos var2, int var3, boolean var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Direction var6 = HopperBlock.getFacing(var3);
        double var7 = 0.625;
        this.prepare(0.0, var7, 0.0, 1.0, 1.0, 1.0);
        if (var4) {
            var5.begin();
            var5.normal(0.0F, -1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var3), Direction.DOWN);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var3), Direction.UP);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, -1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var3), Direction.NORTH);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var3), Direction.SOUTH);
            var5.end();
            var5.begin();
            var5.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var3), Direction.WEST);
            var5.end();
            var5.begin();
            var5.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var3), Direction.EAST);
            var5.end();
        } else {
            this.tesselateBlock(var1, var2);
        }

        if (!var4) {
            var5.brightness(var1.getLightColor(this.world, var2));
            int var9 = var1.getColor(this.world, var2);
            float var10 = (var9 >> 16 & 0xFF) / 255.0F;
            float var11 = (var9 >> 8 & 0xFF) / 255.0F;
            float var12 = (var9 & 0xFF) / 255.0F;
            if (GameRenderer.anaglyphEnabled) {
                float var13 = (var10 * 30.0F + var11 * 59.0F + var12 * 11.0F) / 100.0F;
                float var14 = (var10 * 30.0F + var11 * 70.0F) / 100.0F;
                float var15 = (var10 * 30.0F + var12 * 70.0F) / 100.0F;
                var10 = var13;
                var11 = var14;
                var12 = var15;
            }

            var5.color(var10, var11, var12);
        }

        Sprite var22 = HopperBlock.getSprite("hopper_outside");
        Sprite var23 = HopperBlock.getSprite("hopper_inside");
        float var24 = 0.125F;
        if (var4) {
            var5.begin();
            var5.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(-1.0F + var24, 0.0, 0.0, var22, Direction.EAST);
            var5.end();
            var5.begin();
            var5.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(1.0F - var24, 0.0, 0.0, var22, Direction.WEST);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, -1.0F + var24, var22, Direction.SOUTH);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, -1.0F);
            this.tesselateFace(0.0, 0.0, 1.0F - var24, var22, Direction.NORTH);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 1.0F, 0.0F);
            this.tesselateFace(0.0, -1.0 + var7, 0.0, var23, Direction.UP);
            var5.end();
        } else {
            double var25 = var2.getX();
            double var27 = var2.getY();
            double var16 = var2.getZ();
            this.tesselateFace(var25 - 1.0 + var24, var27, var16, var22, Direction.EAST);
            this.tesselateFace(var25 + 1.0 - var24, var27, var16, var22, Direction.WEST);
            this.tesselateFace(var25, var27, var16 - 1.0 + var24, var22, Direction.SOUTH);
            this.tesselateFace(var25, var27, var16 + 1.0 - var24, var22, Direction.NORTH);
            this.tesselateFace(var25, var27 - 1.0 + var7, var16, var23, Direction.UP);
        }

        this.setForcedSprite(var22);
        double var26 = 0.25;
        double var28 = 0.25;
        double var29 = var7;
        this.prepare(var26, var28, var26, 1.0 - var26, var29 - 0.002, 1.0 - var26);
        if (var4) {
            var5.begin();
            var5.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, var22, Direction.EAST);
            var5.end();
            var5.begin();
            var5.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, var22, Direction.WEST);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, var22, Direction.SOUTH);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, -1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, var22, Direction.NORTH);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, var22, Direction.NORTH);
            var5.end();
            var5.begin();
            var5.normal(0.0F, -1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, var22, Direction.DOWN);
            var5.end();
        } else {
            this.tesselateBlock(var1, var2);
        }

        if (!var4) {
            double var18 = 0.375;
            double var20 = 0.25;
            this.setForcedSprite(var22);
            switch (var6) {
                case DOWN:
                    this.prepare(var18, 0.0, var18, 1.0 - var18, 0.25, 1.0 - var18);
                    this.tesselateBlock(var1, var2);
                    break;
                case NORTH:
                    this.prepare(var18, var28, 0.0, 1.0 - var18, var28 + var20, var26);
                    this.tesselateBlock(var1, var2);
                    break;
                case SOUTH:
                    this.prepare(var18, var28, 1.0 - var26, 1.0 - var18, var28 + var20, 1.0);
                    this.tesselateBlock(var1, var2);
                    break;
                case WEST:
                    this.prepare(0.0, var28, var18, var26, var28 + var20, 1.0 - var18);
                    this.tesselateBlock(var1, var2);
                    break;
                case EAST:
                    this.prepare(1.0 - var26, var28, var18, 1.0, var28 + var20, 1.0 - var18);
                    this.tesselateBlock(var1, var2);
            }
        }

        this.clearForcedSprite();
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.tesselateHopper((HopperBlock)var1, BlockPos.ORIGIN, 0, true);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}

