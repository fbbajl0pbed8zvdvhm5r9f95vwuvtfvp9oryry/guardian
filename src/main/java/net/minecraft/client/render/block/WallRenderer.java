package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.WallBlock;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WallRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateWall((WallBlock)var1, var2);
    }

    public boolean tesselateWall(WallBlock var1, BlockPos var2) {
        boolean var3 = var1.shouldConnectTo(this.world, var2.west());
        boolean var4 = var1.shouldConnectTo(this.world, var2.east());
        boolean var5 = var1.shouldConnectTo(this.world, var2.north());
        boolean var6 = var1.shouldConnectTo(this.world, var2.south());
        boolean var7 = var5 && var6 && !var3 && !var4;
        boolean var8 = !var5 && !var6 && var3 && var4;
        boolean var9 = this.world.isAir(var2.up());
        if ((var7 || var8) && var9) {
            if (var7) {
                this.prepare(0.3125, 0.0, 0.0, 0.6875, 0.8125, 1.0);
                this.tesselateBlock(var1, var2);
            } else {
                this.prepare(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2);
            }
        } else {
            this.prepare(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            this.tesselateBlock(var1, var2);
            if (var3) {
                this.prepare(0.0, 0.0, 0.3125, 0.25, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2);
            }

            if (var4) {
                this.prepare(0.75, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2);
            }

            if (var5) {
                this.prepare(0.3125, 0.0, 0.0, 0.6875, 0.8125, 0.25);
                this.tesselateBlock(var1, var2);
            }

            if (var6) {
                this.prepare(0.3125, 0.0, 0.75, 0.6875, 0.8125, 1.0);
                this.tesselateBlock(var1, var2);
            }
        }

        var1.updateShape(this.world, var2);
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;

        for (int var5 = 0; var5 < 2; var5++) {
            if (var5 == 0) {
                this.prepare(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
            }

            if (var5 == 1) {
                this.prepare(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            var4.begin();
            var4.normal(0.0F, -1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var2), Direction.DOWN);
            var4.end();
            var4.begin();
            var4.normal(0.0F, 1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var2), Direction.UP);
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, -1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var2), Direction.NORTH);
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var2), Direction.SOUTH);
            var4.end();
            var4.begin();
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var2), Direction.WEST);
            var4.end();
            var4.begin();
            var4.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var2), Direction.EAST);
            var4.end();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }

        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}

