package net.minecraft.client.resource.model;

import com.google.gson.JsonArray;
import javax.vecmath.AxisAngle4f;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BakedModel__Quad {
    private Direction normal;
    private float shade;
    private boolean tint;
    private boolean overlay;
    private int[] f_5007946;
    private int[] f_0846623;

    public BakedModel__Quad(BakedModel var1, Direction var2, JsonArray var3, Vector3f var4, Vector3f var5, float var6) {
        this.f_5921310 = var1;
        this.normal = Direction.DOWN;
        this.shade = 1.0F;
        this.tint = false;
        this.overlay = false;
        this.f_5007946 = new int[28];
        this.f_0846623 = new int[28];
        float var7 = 16.0F / var6;
        float[] var8 = new float[Direction.values().length];
        var8[Direction.WEST.getId()] = var4.x;
        var8[Direction.DOWN.getId()] = var4.y;
        var8[Direction.NORTH.getId()] = var4.z;
        var8[Direction.EAST.getId()] = var5.x;
        var8[Direction.UP.getId()] = var5.y;
        var8[Direction.SOUTH.getId()] = var5.z;
        BakedModel__BlockFace var9 = BakedModel__BlockFace.byDirection(var2);
        this.f_5007946[0] = this.f_0846623[0] = Float.floatToRawIntBits(var8[var9.f_8753600.x]);
        this.f_5007946[1] = this.f_0846623[1] = Float.floatToRawIntBits(var8[var9.f_8753600.y]);
        this.f_5007946[2] = this.f_0846623[2] = Float.floatToRawIntBits(var8[var9.f_8753600.z]);
        this.f_5007946[3] = this.f_0846623[3] = -1;
        this.f_5007946[4] = this.f_0846623[4] = Float.floatToRawIntBits(var3.get(0).getAsFloat() * var7);
        this.f_5007946[5] = this.f_0846623[5] = Float.floatToRawIntBits(var3.get(1).getAsFloat() * var7);
        this.f_5007946[7] = this.f_0846623[7] = Float.floatToRawIntBits(var8[var9.f_9556669.x]);
        this.f_5007946[8] = this.f_0846623[8] = Float.floatToRawIntBits(var8[var9.f_9556669.y]);
        this.f_5007946[9] = this.f_0846623[9] = Float.floatToRawIntBits(var8[var9.f_9556669.z]);
        this.f_5007946[10] = this.f_0846623[10] = -1;
        this.f_5007946[11] = this.f_0846623[11] = Float.floatToRawIntBits(var3.get(0).getAsFloat() * var7);
        this.f_5007946[12] = this.f_0846623[12] = Float.floatToRawIntBits(var3.get(3).getAsFloat() * var7);
        this.f_5007946[14] = this.f_0846623[14] = Float.floatToRawIntBits(var8[var9.f_4878944.x]);
        this.f_5007946[15] = this.f_0846623[15] = Float.floatToRawIntBits(var8[var9.f_4878944.y]);
        this.f_5007946[16] = this.f_0846623[16] = Float.floatToRawIntBits(var8[var9.f_4878944.z]);
        this.f_5007946[17] = this.f_0846623[17] = -1;
        this.f_5007946[18] = this.f_0846623[18] = Float.floatToRawIntBits(var3.get(2).getAsFloat() * var7);
        this.f_5007946[19] = this.f_0846623[19] = Float.floatToRawIntBits(var3.get(3).getAsFloat() * var7);
        this.f_5007946[21] = this.f_0846623[21] = Float.floatToRawIntBits(var8[var9.f_1741225.x]);
        this.f_5007946[22] = this.f_0846623[22] = Float.floatToRawIntBits(var8[var9.f_1741225.y]);
        this.f_5007946[23] = this.f_0846623[23] = Float.floatToRawIntBits(var8[var9.f_1741225.z]);
        this.f_5007946[24] = this.f_0846623[24] = -1;
        this.f_5007946[25] = this.f_0846623[25] = Float.floatToRawIntBits(var3.get(2).getAsFloat() * var7);
        this.f_5007946[26] = this.f_0846623[26] = Float.floatToRawIntBits(var3.get(1).getAsFloat() * var7);
    }

    public void m_4244577(Vector3f var1, Vector3f var2, boolean var3) {
        if (!var3 || this.m_4030132(var1)) {
            float var4 = var1.x == 0.0F ? 0.0F : 1.0F;
            float var5 = var1.y == 0.0F ? 0.0F : 1.0F;
            float var6 = var1.z == 0.0F ? 0.0F : 1.0F;
            float var7 = 0.0F;
            if (var1.x != 0.0F) {
                var7 = var1.x * (float) (Math.PI / 180.0);
            }

            if (var1.y != 0.0F) {
                var7 = var1.y * (float) (Math.PI / 180.0);
            }

            if (var1.z != 0.0F) {
                var7 = var1.z * (float) (Math.PI / 180.0);
            }

            Matrix4f var8 = new Matrix4f();
            var8.setIdentity();
            var8.setRotation(new AxisAngle4f(var4, var5, var6, var7));

            for (int var9 = 0; var9 < 4; var9++) {
                int var10 = 7 * var9;
                Vector3f var11 = new Vector3f(
                    Float.intBitsToFloat(this.f_5007946[var10]),
                    Float.intBitsToFloat(this.f_5007946[var10 + 1]),
                    Float.intBitsToFloat(this.f_5007946[var10 + 2])
                );
                var11.sub(var2);
                var8.transform(var11);
                var11.add(var2);
                this.f_5007946[var10] = this.f_0846623[var10] = Float.floatToRawIntBits(var11.x);
                this.f_5007946[var10 + 1] = this.f_0846623[var10 + 1] = Float.floatToRawIntBits(var11.y);
                this.f_5007946[var10 + 2] = this.f_0846623[var10 + 2] = Float.floatToRawIntBits(var11.z);
            }
        }
    }

    public void m_2773182(Vector3f var1) {
        for (int var2 = 0; var2 < 4; var2++) {
            int var3 = 7 * var2;
            Vector3f var4 = new Vector3f(
                Float.intBitsToFloat(this.f_5007946[var3]), Float.intBitsToFloat(this.f_5007946[var3 + 1]), Float.intBitsToFloat(this.f_5007946[var3 + 2])
            );
            var4.add(var1);
            this.f_5007946[var3] = this.f_0846623[var3] = Float.floatToRawIntBits(var4.x);
            this.f_5007946[var3 + 1] = this.f_0846623[var3 + 1] = Float.floatToRawIntBits(var4.y);
            this.f_5007946[var3 + 2] = this.f_0846623[var3 + 2] = Float.floatToRawIntBits(var4.z);
        }
    }

    private boolean m_4030132(Vector3f var1) {
        if (var1.x != 0.0F && var1.x != 45.0F && var1.x != -45.0F) {
            return false;
        }

        if (var1.y != 0.0F && var1.y != 45.0F && var1.y != -45.0F) {
            return false;
        }

        if (var1.z != 0.0F && var1.z != 45.0F && var1.z != -45.0F) {
            return false;
        }

        int var2 = 0;
        if (var1.x != 0.0F) {
            var2++;
        }

        if (var1.y != 0.0F) {
            var2++;
        }

        if (var1.z != 0.0F) {
            var2++;
        }

        return var2 == 1;
    }

    public final int[] m_1466324() {
        return this.f_5007946;
    }

    public final int[] m_2092025() {
        return this.f_0846623;
    }

    public final Direction getNormal() {
        return this.normal;
    }

    public void m_9484821(Direction var1) {
        this.normal = var1;
    }

    public void m_3928894(float var1) {
        this.shade = var1;
        int var2 = MathHelper.clamp((int)(var1 * 255.0F), 0, 255);
        this.f_5007946[3] = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
        this.f_5007946[10] = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
        this.f_5007946[17] = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
        this.f_5007946[24] = 0xFF000000 | var2 << 16 | var2 << 8 | var2;
    }

    public boolean hasTint() {
        return this.tint;
    }

    public void m_6973819(boolean var1) {
        this.tint = var1;
    }

    public boolean m_0967755() {
        return this.overlay;
    }

    public void m_3313366(boolean var1) {
        this.overlay = var1;
    }
}

