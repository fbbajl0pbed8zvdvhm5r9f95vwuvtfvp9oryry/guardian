package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2401;
import net.minecraft.class_2402;
import net.minecraft.client.render.model.json.ModelElementFace;
import net.minecraft.client.render.model.json.ModelElementTexture;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

@Environment(EnvType.CLIENT)
public class BakedQuadFactory {
    private static final float MIN_SCALE = 1.0F / (float)Math.cos((float) (Math.PI / 8)) - 1.0F;
    private static final float MAX_SCALE = 1.0F / (float)Math.cos((float) (Math.PI / 4)) - 1.0F;

    public BakedQuad bake(
        Vector3f var1,
        Vector3f var2,
        ModelElementFace var3,
        Sprite var4,
        Direction var5,
        ModelRotation var6,
        net.minecraft.client.render.model.json.ModelRotation var7,
        boolean var8,
        boolean var9
    ) {
        int[] var10 = this.packVertexData(var3, var4, var5, this.getPositionMatrix(var1, var2), var6, var7, var8, var9);
        Direction var11 = decodeDirection(var10);
        if (var8) {
            this.uvLock(var10, var11, var3.textureReference, var4);
        }

        if (var7 == null) {
            this.encodeDirection(var10, var11);
        }

        return new BakedQuad(var10, var3.tintIndex, var11);
    }

    private int[] packVertexData(
        ModelElementFace var1,
        Sprite var2,
        Direction var3,
        float[] var4,
        ModelRotation var5,
        net.minecraft.client.render.model.json.ModelRotation var6,
        boolean var7,
        boolean var8
    ) {
        int[] var9 = new int[28];

        for (int var10 = 0; var10 < 4; var10++) {
            this.packVertexData(var9, var10, var3, var1, var4, var2, var5, var6, var7, var8);
        }

        return var9;
    }

    private int method_10051(Direction var1) {
        float var2 = this.getBrightness(var1);
        int var3 = MathHelper.clamp((int)(var2 * 255.0F), 0, 255);
        return 0xFF000000 | var3 << 16 | var3 << 8 | var3;
    }

    private float getBrightness(Direction var1) {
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

    private float[] getPositionMatrix(Vector3f var1, Vector3f var2) {
        float[] var3 = new float[Direction.values().length];
        var3[class_2401.field_10691] = var1.x / 16.0F;
        var3[class_2401.field_10690] = var1.y / 16.0F;
        var3[class_2401.field_10689] = var1.z / 16.0F;
        var3[class_2401.field_10688] = var2.x / 16.0F;
        var3[class_2401.field_10687] = var2.y / 16.0F;
        var3[class_2401.field_10686] = var2.z / 16.0F;
        return var3;
    }

    private void packVertexData(
        int[] var1,
        int var2,
        Direction var3,
        ModelElementFace var4,
        float[] var5,
        Sprite var6,
        ModelRotation var7,
        net.minecraft.client.render.model.json.ModelRotation var8,
        boolean var9,
        boolean var10
    ) {
        Direction var11 = var7.rotate(var3);
        int var12 = var10 ? this.method_10051(var11) : -1;
        class_2402 var13 = CubeFace.getFace(var3).method_9773(var2);
        Vector3f var14 = new Vector3f(var5[var13.field_10692], var5[var13.field_10693], var5[var13.field_10694]);
        this.rotateVertex(var14, var8);
        int var15 = this.transformVertex(var14, var3, var2, var7, var9);
        this.packVertexData(var1, var15, var2, var14, var12, var6, var4.textureReference);
    }

    private void packVertexData(int[] var1, int var2, int var3, Vector3f var4, int var5, Sprite var6, ModelElementTexture var7) {
        int var8 = var2 * 7;
        var1[var8] = Float.floatToRawIntBits(var4.x);
        var1[var8 + 1] = Float.floatToRawIntBits(var4.y);
        var1[var8 + 2] = Float.floatToRawIntBits(var4.z);
        var1[var8 + 3] = var5;
        var1[var8 + 4] = Float.floatToRawIntBits(var6.getFrameU(var7.method_9999(var3)));
        var1[var8 + 4 + 1] = Float.floatToRawIntBits(var6.getFrameV(var7.method_10001(var3)));
    }

    private void rotateVertex(Vector3f var1, net.minecraft.client.render.model.json.ModelRotation var2) {
        if (var2 != null) {
            Matrix4f var3 = this.method_10048();
            Vector3f var4 = new Vector3f(0.0F, 0.0F, 0.0F);
            switch (var2.field_10922) {
                case X:
                    Matrix4f.rotate(var2.angle * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), var3, var3);
                    var4.set(0.0F, 1.0F, 1.0F);
                    break;
                case Y:
                    Matrix4f.rotate(var2.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), var3, var3);
                    var4.set(1.0F, 0.0F, 1.0F);
                    break;
                case Z:
                    Matrix4f.rotate(var2.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 0.0F, 1.0F), var3, var3);
                    var4.set(1.0F, 1.0F, 0.0F);
            }

            if (var2.rescale) {
                if (Math.abs(var2.angle) == 22.5F) {
                    var4.scale(MIN_SCALE);
                } else {
                    var4.scale(MAX_SCALE);
                }

                Vector3f.add(var4, new Vector3f(1.0F, 1.0F, 1.0F), var4);
            } else {
                var4.set(1.0F, 1.0F, 1.0F);
            }

            this.transformVertex(var1, new Vector3f(var2.rotation), var3, var4);
        }
    }

    public int transformVertex(Vector3f var1, Direction var2, int var3, ModelRotation var4, boolean var5) {
        if (var4 == ModelRotation.X0_Y0) {
            return var3;
        }

        this.transformVertex(var1, new Vector3f(0.5F, 0.5F, 0.5F), var4.getMatrix(), new Vector3f(1.0F, 1.0F, 1.0F));
        return var4.rotate(var2, var3);
    }

    private void transformVertex(Vector3f var1, Vector3f var2, Matrix4f var3, Vector3f var4) {
        Vector4f var5 = new Vector4f(var1.x - var2.x, var1.y - var2.y, var1.z - var2.z, 1.0F);
        Matrix4f.transform(var3, var5, var5);
        var5.x = var5.x * var4.x;
        var5.y = var5.y * var4.y;
        var5.z = var5.z * var4.z;
        var1.set(var5.x + var2.x, var5.y + var2.y, var5.z + var2.z);
    }

    private Matrix4f method_10048() {
        Matrix4f var1 = new Matrix4f();
        var1.setIdentity();
        return var1;
    }

    public static Direction decodeDirection(int[] var0) {
        Vector3f var1 = new Vector3f(Float.intBitsToFloat(var0[0]), Float.intBitsToFloat(var0[1]), Float.intBitsToFloat(var0[2]));
        Vector3f var2 = new Vector3f(Float.intBitsToFloat(var0[7]), Float.intBitsToFloat(var0[8]), Float.intBitsToFloat(var0[9]));
        Vector3f var3 = new Vector3f(Float.intBitsToFloat(var0[14]), Float.intBitsToFloat(var0[15]), Float.intBitsToFloat(var0[16]));
        Vector3f var4 = new Vector3f();
        Vector3f var5 = new Vector3f();
        Vector3f var6 = new Vector3f();
        Vector3f.sub(var1, var2, var4);
        Vector3f.sub(var3, var2, var5);
        Vector3f.cross(var5, var4, var6);
        float var7 = (float)Math.sqrt(var6.x * var6.x + var6.y * var6.y + var6.z * var6.z);
        var6.x /= var7;
        var6.y /= var7;
        var6.z /= var7;
        Direction var8 = null;
        float var9 = 0.0F;

        for (Direction var13 : Direction.values()) {
            Vec3i var14 = var13.getVector();
            Vector3f var15 = new Vector3f(var14.getX(), var14.getY(), var14.getZ());
            float var16 = Vector3f.dot(var6, var15);
            if (var16 >= 0.0F && var16 > var9) {
                var9 = var16;
                var8 = var13;
            }
        }

        return var8 == null ? Direction.UP : var8;
    }

    public void uvLock(int[] var1, Direction var2, ModelElementTexture var3, Sprite var4) {
        for (int var5 = 0; var5 < 4; var5++) {
            this.lockVertex(var5, var1, var2, var3, var4);
        }
    }

    private void encodeDirection(int[] var1, Direction var2) {
        int[] var3 = new int[var1.length];
        System.arraycopy(var1, 0, var3, 0, var1.length);
        float[] var4 = new float[Direction.values().length];
        var4[class_2401.field_10691] = 999.0F;
        var4[class_2401.field_10690] = 999.0F;
        var4[class_2401.field_10689] = 999.0F;
        var4[class_2401.field_10688] = -999.0F;
        var4[class_2401.field_10687] = -999.0F;
        var4[class_2401.field_10686] = -999.0F;

        for (int var5 = 0; var5 < 4; var5++) {
            int var6 = 7 * var5;
            float var7 = Float.intBitsToFloat(var3[var6]);
            float var8 = Float.intBitsToFloat(var3[var6 + 1]);
            float var9 = Float.intBitsToFloat(var3[var6 + 2]);
            if (var7 < var4[class_2401.field_10691]) {
                var4[class_2401.field_10691] = var7;
            }

            if (var8 < var4[class_2401.field_10690]) {
                var4[class_2401.field_10690] = var8;
            }

            if (var9 < var4[class_2401.field_10689]) {
                var4[class_2401.field_10689] = var9;
            }

            if (var7 > var4[class_2401.field_10688]) {
                var4[class_2401.field_10688] = var7;
            }

            if (var8 > var4[class_2401.field_10687]) {
                var4[class_2401.field_10687] = var8;
            }

            if (var9 > var4[class_2401.field_10686]) {
                var4[class_2401.field_10686] = var9;
            }
        }

        CubeFace var17 = CubeFace.getFace(var2);

        for (int var18 = 0; var18 < 4; var18++) {
            int var19 = 7 * var18;
            class_2402 var20 = var17.method_9773(var18);
            float var21 = var4[var20.field_10692];
            float var10 = var4[var20.field_10693];
            float var11 = var4[var20.field_10694];
            var1[var19] = Float.floatToRawIntBits(var21);
            var1[var19 + 1] = Float.floatToRawIntBits(var10);
            var1[var19 + 2] = Float.floatToRawIntBits(var11);

            for (int var12 = 0; var12 < 4; var12++) {
                int var13 = 7 * var12;
                float var14 = Float.intBitsToFloat(var3[var13]);
                float var15 = Float.intBitsToFloat(var3[var13 + 1]);
                float var16 = Float.intBitsToFloat(var3[var13 + 2]);
                if (MathHelper.approximatelyEquals(var21, var14)
                    && MathHelper.approximatelyEquals(var10, var15)
                    && MathHelper.approximatelyEquals(var11, var16)) {
                    var1[var19 + 4] = var3[var13 + 4];
                    var1[var19 + 4 + 1] = var3[var13 + 4 + 1];
                }
            }
        }
    }

    private void lockVertex(int var1, int[] var2, Direction var3, ModelElementTexture var4, Sprite var5) {
        int var6 = 7 * var1;
        float var7 = Float.intBitsToFloat(var2[var6]);
        float var8 = Float.intBitsToFloat(var2[var6 + 1]);
        float var9 = Float.intBitsToFloat(var2[var6 + 2]);
        if (var7 < -0.1F || var7 >= 1.1F) {
            var7 -= MathHelper.floor(var7);
        }

        if (var8 < -0.1F || var8 >= 1.1F) {
            var8 -= MathHelper.floor(var8);
        }

        if (var9 < -0.1F || var9 >= 1.1F) {
            var9 -= MathHelper.floor(var9);
        }

        float var10 = 0.0F;
        float var11 = 0.0F;
        switch (var3) {
            case DOWN:
                var10 = var7 * 16.0F;
                var11 = (1.0F - var9) * 16.0F;
                break;
            case UP:
                var10 = var7 * 16.0F;
                var11 = var9 * 16.0F;
                break;
            case NORTH:
                var10 = (1.0F - var7) * 16.0F;
                var11 = (1.0F - var8) * 16.0F;
                break;
            case SOUTH:
                var10 = var7 * 16.0F;
                var11 = (1.0F - var8) * 16.0F;
                break;
            case WEST:
                var10 = var9 * 16.0F;
                var11 = (1.0F - var8) * 16.0F;
                break;
            case EAST:
                var10 = (1.0F - var9) * 16.0F;
                var11 = (1.0F - var8) * 16.0F;
        }

        int var12 = var4.getDirectionIndex(var1) * 7;
        var2[var12 + 4] = Float.floatToRawIntBits(var5.getFrameU(var10));
        var2[var12 + 4 + 1] = Float.floatToRawIntBits(var5.getFrameV(var11));
    }
}

