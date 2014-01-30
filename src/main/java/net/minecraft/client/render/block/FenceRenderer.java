package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FenceRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateFence((FenceBlock)var1, var2);
    }

    public boolean tesselateFence(FenceBlock var1, BlockPos var2) {
        float var3 = 0.375F;
        float var4 = 0.625F;
        this.prepare(var3, 0.0, var3, var4, 1.0, var4);
        this.tesselateBlock(var1, var2);
        boolean var5 = false;
        boolean var6 = false;
        if (var1.shouldConnectTo(this.world, var2.west()) || var1.shouldConnectTo(this.world, var2.east())) {
            var5 = true;
        }

        if (var1.shouldConnectTo(this.world, var2.north()) || var1.shouldConnectTo(this.world, var2.south())) {
            var6 = true;
        }

        boolean var7 = var1.shouldConnectTo(this.world, var2.west());
        boolean var8 = var1.shouldConnectTo(this.world, var2.east());
        boolean var9 = var1.shouldConnectTo(this.world, var2.north());
        boolean var10 = var1.shouldConnectTo(this.world, var2.south());
        if (!var5 && !var6) {
            var5 = true;
        }

        var3 = 0.4375F;
        var4 = 0.5625F;
        float var11 = 0.75F;
        float var12 = 0.9375F;
        float var13 = var7 ? 0.0F : var3;
        float var14 = var8 ? 1.0F : var4;
        float var15 = var9 ? 0.0F : var3;
        float var16 = var10 ? 1.0F : var4;
        this.f_45954551 = true;
        if (var5) {
            this.prepare(var13, var11, var3, var14, var12, var4);
            this.tesselateBlock(var1, var2);
        }

        if (var6) {
            this.prepare(var3, var11, var15, var4, var12, var16);
            this.tesselateBlock(var1, var2);
        }

        var11 = 0.375F;
        var12 = 0.5625F;
        if (var5) {
            this.prepare(var13, var11, var3, var14, var12, var4);
            this.tesselateBlock(var1, var2);
        }

        if (var6) {
            this.prepare(var3, var11, var15, var4, var12, var16);
            this.tesselateBlock(var1, var2);
        }

        this.f_45954551 = false;
        var1.updateShape(this.world, var2);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;

        for (int var5 = 0; var5 < 4; var5++) {
            float var6 = 0.125F;
            if (var5 == 0) {
                this.prepare(0.5F - var6, 0.0, 0.0, 0.5F + var6, 1.0, var6 * 2.0F);
            }

            if (var5 == 1) {
                this.prepare(0.5F - var6, 0.0, 1.0F - var6 * 2.0F, 0.5F + var6, 1.0, 1.0);
            }

            var6 = 0.0625F;
            if (var5 == 2) {
                this.prepare(0.5F - var6, 1.0F - var6 * 3.0F, -var6 * 2.0F, 0.5F + var6, 1.0F - var6, 1.0F + var6 * 2.0F);
            }

            if (var5 == 3) {
                this.prepare(0.5F - var6, 0.5F - var6 * 3.0F, -var6 * 2.0F, 0.5F + var6, 0.5F - var6, 1.0F + var6 * 2.0F);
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

        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}

