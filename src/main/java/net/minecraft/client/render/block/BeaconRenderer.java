package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateBeacon((BeaconBlock)var1, var2);
    }

    private boolean tesselateBeacon(BeaconBlock var1, BlockPos var2) {
        float var3 = 0.1875F;
        this.setForcedSprite(this.getTopSprite(Blocks.GLASS));
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = true;
        this.setForcedSprite(this.getTopSprite(Blocks.OBSIDIAN));
        this.prepare(0.125, 0.00625F, 0.125, 0.875, var3, 0.875);
        this.tesselateBlock(var1, var2);
        this.setForcedSprite(this.getTopSprite(Blocks.BEACON));
        this.prepare(0.1875, var3, 0.1875, 0.8125, 0.875, 0.8125);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = false;
        this.clearForcedSprite();
        return true;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;

        for (int var5 = 0; var5 < 3; var5++) {
            if (var5 == 0) {
                this.prepare(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875);
                this.setForcedSprite(this.getTopSprite(Blocks.OBSIDIAN));
            } else if (var5 == 1) {
                this.prepare(0.1875, 0.1875, 0.1875, 0.8125, 0.875, 0.8125);
                this.setForcedSprite(this.getTopSprite(Blocks.BEACON));
            } else if (var5 == 2) {
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.setForcedSprite(this.getTopSprite(Blocks.GLASS));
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
        this.clearForcedSprite();
    }
}

