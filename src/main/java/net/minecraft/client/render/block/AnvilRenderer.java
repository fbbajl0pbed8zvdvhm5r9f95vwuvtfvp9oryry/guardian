package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AnvilRenderer extends BlockRenderer {
    @Override
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateAnvil((AnvilBlock)var1, var2, this.world, this.world.getBlockMetadata(var2));
    }

    public boolean tesselateAnvil(AnvilBlock var1, BlockPos var2, WorldView var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(var3, var2));
        int var6 = var1.getColor(var3, var2);
        float var7 = (var6 >> 16 & 0xFF) / 255.0F;
        float var8 = (var6 >> 8 & 0xFF) / 255.0F;
        float var9 = (var6 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var10 = (var7 * 30.0F + var8 * 59.0F + var9 * 11.0F) / 100.0F;
            float var11 = (var7 * 30.0F + var8 * 70.0F) / 100.0F;
            float var12 = (var7 * 30.0F + var9 * 70.0F) / 100.0F;
            var7 = var10;
            var8 = var11;
            var9 = var12;
        }

        var5.color(var7, var8, var9);
        return this.tesselateAnvil(var1, var2, var4, false);
    }

    private boolean tesselateAnvil(AnvilBlock var1, BlockPos var2, int var3, boolean var4) {
        int var5 = var4 ? 0 : var3 & 3;
        Direction var6 = Direction.byIdHorizontal(var5);
        boolean var7 = false;
        float var8 = 0.0F;
        switch (var6) {
            case NORTH:
                this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                break;
            case SOUTH:
                this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_CW;
                this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_180;
                this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_180;
                break;
            case WEST:
                this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CW;
                var7 = true;
                break;
            case EAST:
                this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_CW;
                this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_CW;
                this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_CCW;
                var7 = true;
        }

        var8 = this.tesselateAnvilPart(var1, var2, 0, var8, 0.75F, 0.25F, 0.75F, var7, var4, var3);
        var8 = this.tesselateAnvilPart(var1, var2, 1, var8, 0.5F, 0.0625F, 0.625F, var7, var4, var3);
        var8 = this.tesselateAnvilPart(var1, var2, 2, var8, 0.25F, 0.3125F, 0.5F, var7, var4, var3);
        var8 = this.tesselateAnvilPart(var1, var2, 3, var8, 0.625F, 0.375F, 1.0F, var7, var4, var3);
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.faceRotations[Direction.NORTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.SOUTH.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.EAST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.WEST.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.UP.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        this.faceRotations[Direction.DOWN.getId()] = BlockRenderer__Rotation.FLIP_NONE;
        return true;
    }

    private float tesselateAnvilPart(
        AnvilBlock var1, BlockPos var2, int var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9, int var10
    ) {
        if (var8) {
            float var11 = var5;
            var5 = var7;
            var7 = var11;
        }

        var5 /= 2.0F;
        var7 /= 2.0F;
        var1.currentRenderPart = var3;
        this.prepare(0.5F - var5, var4, 0.5F - var7, 0.5F + var5, var4 + var6, 0.5F + var7);
        if (var9) {
            Tesselator var14 = Tesselator.INSTANCE;
            var14.begin();
            var14.normal(0.0F, -1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var10), Direction.DOWN);
            var14.end();
            var14.begin();
            var14.normal(0.0F, 1.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var10), Direction.UP);
            var14.end();
            var14.begin();
            var14.normal(0.0F, 0.0F, -1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var10), Direction.NORTH);
            var14.end();
            var14.begin();
            var14.normal(0.0F, 0.0F, 1.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var10), Direction.SOUTH);
            var14.end();
            var14.begin();
            var14.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var10), Direction.WEST);
            var14.end();
            var14.begin();
            var14.normal(1.0F, 0.0F, 0.0F);
            this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var10), Direction.EAST);
            var14.end();
        } else {
            this.tesselateBlock(var1, var2);
        }

        return var4 + var6;
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.glColor(var1, var2, var3);
        this.prepare(var1);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.tesselateAnvil((AnvilBlock)var1, BlockPos.ORIGIN, var2 << 2, true);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}

