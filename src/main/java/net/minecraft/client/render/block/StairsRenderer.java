package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class StairsRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateStairs((StairsBlock)var1, var2);
    }

    public boolean tesselateStairs(StairsBlock var1, BlockPos var2) {
        var1.setBaseShapeForCollisions(this.world, var2);
        this.prepare(var1);
        this.tesselateBlock(var1, var2);
        this.f_45954551 = true;
        boolean var3 = var1.isInnerStair(this.world, var2);
        this.prepare(var1);
        this.tesselateBlock(var1, var2);
        if (var3 && var1.setStepShapeForCollisions(this.world, var2)) {
            this.prepare(var1);
            this.tesselateBlock(var1, var2);
        }

        this.f_45954551 = false;
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;

        for (int var5 = 0; var5 < 2; var5++) {
            if (var5 == 0) {
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.5);
            }

            if (var5 == 1) {
                this.prepare(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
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

