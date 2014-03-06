package net.minecraft.client.resource.model;

import javax.vecmath.AxisAngle4f;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.TextureCoordinates;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BakedQuad {
    private final Vector3f from;
    private final Vector3f to;
    private final Direction normal;
    private final Direction blockFace;
    private final float shade;
    private final boolean tint;
    private final boolean overlay;
    private int[] f_89529337 = new int[28];
    private int[] f_70976122 = new int[28];

    public BakedQuad(Direction var1, TextureCoordinates var2, Vector3f var3, Vector3f var4, float var5, boolean var6, boolean var7, Direction var8) {
        this.from = var3;
        this.to = var4;
        this.shade = var5;
        this.tint = var6;
        this.overlay = var7;
        this.normal = var8;
        this.blockFace = var1;
        float[] var9 = new float[Direction.values().length];
        var9[Direction.WEST.getId()] = var3.x / 16.0F;
        var9[Direction.DOWN.getId()] = var3.y / 16.0F;
        var9[Direction.NORTH.getId()] = var3.z / 16.0F;
        var9[Direction.EAST.getId()] = var4.x / 16.0F;
        var9[Direction.UP.getId()] = var4.y / 16.0F;
        var9[Direction.SOUTH.getId()] = var4.z / 16.0F;
        BakedQuad__BlockFace var10 = BakedQuad__BlockFace.byDirection(var1);
        this.f_89529337[0] = this.f_70976122[0] = Float.floatToRawIntBits(var9[var10.f_77309093.x]);
        this.f_89529337[1] = this.f_70976122[1] = Float.floatToRawIntBits(var9[var10.f_77309093.y]);
        this.f_89529337[2] = this.f_70976122[2] = Float.floatToRawIntBits(var9[var10.f_77309093.z]);
        this.f_89529337[3] = this.f_70976122[3] = -1;
        this.f_89529337[4] = this.f_70976122[4] = Float.floatToRawIntBits(var2.getU(0));
        this.f_89529337[5] = this.f_70976122[5] = Float.floatToRawIntBits(var2.getV(0));
        this.f_89529337[7] = this.f_70976122[7] = Float.floatToRawIntBits(var9[var10.f_10173717.x]);
        this.f_89529337[8] = this.f_70976122[8] = Float.floatToRawIntBits(var9[var10.f_10173717.y]);
        this.f_89529337[9] = this.f_70976122[9] = Float.floatToRawIntBits(var9[var10.f_10173717.z]);
        this.f_89529337[10] = this.f_70976122[10] = -1;
        this.f_89529337[11] = this.f_70976122[11] = Float.floatToRawIntBits(var2.getU(1));
        this.f_89529337[12] = this.f_70976122[12] = Float.floatToRawIntBits(var2.getV(1));
        this.f_89529337[14] = this.f_70976122[14] = Float.floatToRawIntBits(var9[var10.f_12165424.x]);
        this.f_89529337[15] = this.f_70976122[15] = Float.floatToRawIntBits(var9[var10.f_12165424.y]);
        this.f_89529337[16] = this.f_70976122[16] = Float.floatToRawIntBits(var9[var10.f_12165424.z]);
        this.f_89529337[17] = this.f_70976122[17] = -1;
        this.f_89529337[18] = this.f_70976122[18] = Float.floatToRawIntBits(var2.getU(2));
        this.f_89529337[19] = this.f_70976122[19] = Float.floatToRawIntBits(var2.getV(2));
        this.f_89529337[21] = this.f_70976122[21] = Float.floatToRawIntBits(var9[var10.f_23453342.x]);
        this.f_89529337[22] = this.f_70976122[22] = Float.floatToRawIntBits(var9[var10.f_23453342.y]);
        this.f_89529337[23] = this.f_70976122[23] = Float.floatToRawIntBits(var9[var10.f_23453342.z]);
        this.f_89529337[24] = this.f_70976122[24] = -1;
        this.f_89529337[25] = this.f_70976122[25] = Float.floatToRawIntBits(var2.getU(3));
        this.f_89529337[26] = this.f_70976122[26] = Float.floatToRawIntBits(var2.getV(3));
        int var11 = MathHelper.clamp((int)(var5 * 255.0F), 0, 255);
        this.f_89529337[3] = 0xFF000000 | var11 << 16 | var11 << 8 | var11;
        this.f_89529337[10] = 0xFF000000 | var11 << 16 | var11 << 8 | var11;
        this.f_89529337[17] = 0xFF000000 | var11 << 16 | var11 << 8 | var11;
        this.f_89529337[24] = 0xFF000000 | var11 << 16 | var11 << 8 | var11;
    }

    public BakedQuad m_04816876(Vector3f var1, Matrix4f var2, Vector3f var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            int var5 = 7 * var4;
            Vector3f var6 = new Vector3f(
                Float.intBitsToFloat(this.f_89529337[var5]), Float.intBitsToFloat(this.f_89529337[var5 + 1]), Float.intBitsToFloat(this.f_89529337[var5 + 2])
            );
            var6.sub(var1);
            var2.transform(var6);
            var6.x = var6.x * var3.x;
            var6.y = var6.y * var3.y;
            var6.z = var6.z * var3.z;
            var6.add(var1);
            this.f_89529337[var5] = this.f_70976122[var5] = Float.floatToRawIntBits(var6.x);
            this.f_89529337[var5 + 1] = this.f_70976122[var5 + 1] = Float.floatToRawIntBits(var6.y);
            this.f_89529337[var5 + 2] = this.f_70976122[var5 + 2] = Float.floatToRawIntBits(var6.z);
        }

        return this;
    }

    public BakedQuad m_45106507(Vector3f var1, Vector3f var2, Vector3f var3) {
        float var4 = var2.x == 0.0F ? 0.0F : 1.0F;
        float var5 = var2.y == 0.0F ? 0.0F : 1.0F;
        float var6 = var2.z == 0.0F ? 0.0F : 1.0F;
        Matrix4f var7 = new Matrix4f();
        var7.setIdentity();
        var7.setRotation(new AxisAngle4f(var4, 0.0F, 0.0F, var2.x * (float) (Math.PI / 180.0)));
        Matrix4f var8 = new Matrix4f();
        var8.setIdentity();
        var8.setRotation(new AxisAngle4f(0.0F, var5, 0.0F, var2.y * (float) (Math.PI / 180.0)));
        Matrix4f var9 = new Matrix4f();
        var9.setIdentity();
        var9.setRotation(new AxisAngle4f(0.0F, 0.0F, var6, var2.z * (float) (Math.PI / 180.0)));
        Matrix4f var10 = new Matrix4f();
        var10.mul(var7, var8);
        var10.mul(var10, var9);
        return this.m_04816876(var1, var10, var3);
    }

    public BakedQuad m_16048094(Vector3f var1) {
        for (int var2 = 0; var2 < 4; var2++) {
            int var3 = 7 * var2;
            Vector3f var4 = new Vector3f(
                Float.intBitsToFloat(this.f_89529337[var3]), Float.intBitsToFloat(this.f_89529337[var3 + 1]), Float.intBitsToFloat(this.f_89529337[var3 + 2])
            );
            var4.add(var1);
            this.f_89529337[var3] = this.f_70976122[var3] = Float.floatToRawIntBits(var4.x);
            this.f_89529337[var3 + 1] = this.f_70976122[var3 + 1] = Float.floatToRawIntBits(var4.y);
            this.f_89529337[var3 + 2] = this.f_70976122[var3 + 2] = Float.floatToRawIntBits(var4.z);
        }

        return this;
    }

    public final int[] m_57809181() {
        return this.f_89529337;
    }

    public final int[] m_74111210() {
        return this.f_70976122;
    }

    public final Direction getNormal() {
        return this.normal;
    }

    public final Direction getBlockFace() {
        return this.blockFace;
    }

    public final Vector3f getFrom() {
        return this.from;
    }

    public final Vector3f getTo() {
        return this.to;
    }

    public boolean hasTint() {
        return this.tint;
    }

    public boolean isOverlay() {
        return this.overlay;
    }
}

