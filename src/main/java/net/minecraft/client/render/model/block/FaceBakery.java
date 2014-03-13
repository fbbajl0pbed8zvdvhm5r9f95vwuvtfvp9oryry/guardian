package net.minecraft.client.render.model.block;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.BakedElement;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class FaceBakery {
    private static final Direction WEST = Direction.WEST;
    private static final Direction NORTH = Direction.NORTH;
    private static final Direction DOWN = Direction.DOWN;
    private static final Direction EAST = Direction.EAST;
    private static final Direction SOUTH = Direction.SOUTH;
    private static final Direction UP = Direction.UP;

    public static int[] computeVertices(BakedElement var0) {
        float[] var1 = m_63256195(var0.getFrom(), var0.getTo());
        int var2 = m_76286383(var0.getShade());
        FaceBakery__BlockFace var3 = FaceBakery__BlockFace.byDirection(var0.getBlockFace());
        int[] var4 = new int[28];

        for (int var5 = 0; var5 < 4; var5++) {
            m_38108943(var4, var5, var3.getVertex(var5), var0.getUv(), var1, var2);
        }

        return var4;
    }

    private static float[] m_63256195(Vector3f var0, Vector3f var1) {
        float[] var2 = new float[Direction.values().length];
        var2[WEST.getId()] = var0.x / 16.0F;
        var2[DOWN.getId()] = var0.y / 16.0F;
        var2[NORTH.getId()] = var0.z / 16.0F;
        var2[EAST.getId()] = var1.x / 16.0F;
        var2[UP.getId()] = var1.y / 16.0F;
        var2[SOUTH.getId()] = var1.z / 16.0F;
        return var2;
    }

    private static int m_76286383(float var0) {
        int var1 = MathHelper.clamp((int)(var0 * 255.0F), 0, 255);
        return 0xFF000000 | var1 << 16 | var1 << 8 | var1;
    }

    private static void m_38108943(int[] var0, int var1, FaceBakery__BlockFace__Vertex var2, TextureCoordinates var3, float[] var4, int var5) {
        int var6 = var1 * 7;
        var0[var6] = Float.floatToRawIntBits(var4[var2.x]);
        var0[var6 + 1] = Float.floatToRawIntBits(var4[var2.y]);
        var0[var6 + 2] = Float.floatToRawIntBits(var4[var2.z]);
        var0[var6 + 3] = var5;
        var0[var6 + 4] = Float.floatToRawIntBits(var3.getU(var1));
        var0[var6 + 4 + 1] = Float.floatToRawIntBits(var3.getV(var1));
    }
}

