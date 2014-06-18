package net.minecraft.client.render.model.block;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.render.block.BlockFace;
import net.minecraft.client.render.block.BlockFace__Vertex;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class FaceBakery {
    public BakedQuad bakeQuad(Vector3f var1, Vector3f var2, BlockElementFace var3, TextureAtlasSprite var4, Direction var5, ModelRotation var6) {
        int[] var7 = this.bakeVertices(var3, var4, var5, this.getShape(var1, var2), var6);
        return new BakedQuad(var7, var3.tintIndex, var4);
    }

    private int[] bakeVertices(BlockElementFace var1, TextureAtlasSprite var2, Direction var3, float[] var4, ModelRotation var5) {
        int var6 = this.getShadeValue(var5.clockwise(var3));
        BlockFace var7 = BlockFace.byDirection(var3);
        int[] var8 = new int[28];

        for (int var9 = 0; var9 < 4; var9++) {
            this.bakeVertex(var8, var9, var7.getVertex(var9), var1, var4, var6, var2);
        }

        return var8;
    }

    private int getShadeValue(Direction var1) {
        float var2 = this.getShade(var1);
        int var3 = MathHelper.clamp((int)(var2 * 255.0F), 0, 255);
        return 0xFF000000 | var3 << 16 | var3 << 8 | var3;
    }

    private float getShade(Direction var1) {
        switch (var1) {
            case DOWN:
                return 0.5F;
            case UP:
                return 1.0F;
            case NORTH:
            case SOUTH:
                return 0.8F;
            case WEST:
            case EAST:
                return 0.6F;
            default:
                return 1.0F;
        }
    }

    private float[] getShape(Vector3f var1, Vector3f var2) {
        float[] var3 = new float[Direction.values().length];
        var3[SharedConstants.WEST] = var1.x / 16.0F;
        var3[SharedConstants.DOWN] = var1.y / 16.0F;
        var3[SharedConstants.NORTH] = var1.z / 16.0F;
        var3[SharedConstants.EAST] = var2.x / 16.0F;
        var3[SharedConstants.UP] = var2.y / 16.0F;
        var3[SharedConstants.SOUTH] = var2.z / 16.0F;
        return var3;
    }

    private void bakeVertex(int[] var1, int var2, BlockFace__Vertex var3, BlockElementFace var4, float[] var5, int var6, TextureAtlasSprite var7) {
        int var8 = var2 * 7;
        var1[var8] = Float.floatToRawIntBits(var5[var3.x]);
        var1[var8 + 1] = Float.floatToRawIntBits(var5[var3.y]);
        var1[var8 + 2] = Float.floatToRawIntBits(var5[var3.z]);
        var1[var8 + 3] = var6;
        var1[var8 + 4] = Float.floatToRawIntBits(var7.getU(var4.getU(var2)));
        var1[var8 + 4 + 1] = Float.floatToRawIntBits(var7.getV(var4.getV(var2)));
    }
}

