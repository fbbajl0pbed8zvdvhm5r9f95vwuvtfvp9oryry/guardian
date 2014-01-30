package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DragonEggRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateDragonEgg((DragonEggBlock)var1, var2);
    }

    public boolean tesselateDragonEgg(DragonEggBlock var1, BlockPos var2) {
        byte var3 = 0;

        for (int var4 = 0; var4 < 8; var4++) {
            byte var5 = 0;
            byte var6 = 1;
            if (var4 == 0) {
                var5 = 2;
            }

            if (var4 == 1) {
                var5 = 3;
            }

            if (var4 == 2) {
                var5 = 4;
            }

            if (var4 == 3) {
                var5 = 5;
                var6 = 2;
            }

            if (var4 == 4) {
                var5 = 6;
                var6 = 3;
            }

            if (var4 == 5) {
                var5 = 7;
                var6 = 5;
            }

            if (var4 == 6) {
                var5 = 6;
                var6 = 2;
            }

            if (var4 == 7) {
                var5 = 3;
            }

            float var7 = var5 / 16.0F;
            float var8 = 1.0F - var3 / 16.0F;
            float var9 = 1.0F - (var3 + var6) / 16.0F;
            var3 += var6;
            this.prepare(0.5F - var7, var9, 0.5F - var7, 0.5F + var7, var8, 0.5F + var7);
            this.tesselateBlock(var1, var2);
        }

        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        byte var5 = 0;
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        var4.begin();

        for (int var6 = 0; var6 < 8; var6++) {
            byte var7 = 0;
            byte var8 = 1;
            if (var6 == 0) {
                var7 = 2;
            }

            if (var6 == 1) {
                var7 = 3;
            }

            if (var6 == 2) {
                var7 = 4;
            }

            if (var6 == 3) {
                var7 = 5;
                var8 = 2;
            }

            if (var6 == 4) {
                var7 = 6;
                var8 = 3;
            }

            if (var6 == 5) {
                var7 = 7;
                var8 = 5;
            }

            if (var6 == 6) {
                var7 = 6;
                var8 = 2;
            }

            if (var6 == 7) {
                var7 = 3;
            }

            float var9 = var7 / 16.0F;
            float var10 = 1.0F - var5 / 16.0F;
            float var11 = 1.0F - (var5 + var8) / 16.0F;
            var5 += var8;
            this.prepare(0.5F - var9, var11, 0.5F - var9, 0.5F + var9, var10, 0.5F + var9);
            var4.normal(0.0F, -1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN), Direction.DOWN);
            var4.normal(0.0F, 1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP), Direction.UP);
            var4.normal(0.0F, 0.0F, -1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH), Direction.NORTH);
            var4.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH), Direction.SOUTH);
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST), Direction.WEST);
            var4.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST), Direction.EAST);
        }

        var4.end();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}

