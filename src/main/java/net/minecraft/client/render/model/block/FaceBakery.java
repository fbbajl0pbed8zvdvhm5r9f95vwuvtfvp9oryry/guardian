package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockFace;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

@Environment(EnvType.CLIENT)
public class FaceBakery {
    private static final float SCALE_22_5_DEGREES = 1.0F / (float)Math.cos((float) (Math.PI / 8)) - 1.0F;
    private static final float SCALE_45_DEGREES = 1.0F / (float)Math.cos((float) (Math.PI / 4)) - 1.0F;

    public BakedQuad bakeQuad(
        Vector3f vector3f,
        Vector3f vector3f2,
        BlockElementFace blockElementFace,
        TextureAtlasSprite textureAtlasSprite,
        Direction direction,
        ModelRotation modelRotation,
        BlockElementRotation blockElementRotation,
        boolean bl,
        boolean bl2
    ) {
        int[] is = this.bakeVertices(
            blockElementFace, textureAtlasSprite, direction, this.getShape(vector3f, vector3f2), modelRotation, blockElementRotation, bl, bl2
        );
        Direction direction2 = getFacing(is);
        if (bl) {
            this.calculateTextureCoords(is, direction2, blockElementFace.textureCoords, textureAtlasSprite);
        }

        if (blockElementRotation == null) {
            this.calculateWinding(is, direction2);
        }

        return new BakedQuad(is, blockElementFace.tintIndex, direction2, textureAtlasSprite);
    }

    private int[] bakeVertices(
        BlockElementFace blockElementFace,
        TextureAtlasSprite textureAtlasSprite,
        Direction direction,
        float[] fs,
        ModelRotation modelRotation,
        BlockElementRotation blockElementRotation,
        boolean bl,
        boolean bl2
    ) {
        int[] is = new int[28];

        for (int i = 0; i < 4; i++) {
            this.bakeVertex(is, i, direction, blockElementFace, fs, textureAtlasSprite, modelRotation, blockElementRotation, bl, bl2);
        }

        return is;
    }

    private int getShadeValue(Direction direction) {
        float f = this.getShade(direction);
        int i = MathHelper.clamp((int)(f * 255.0F), 0, 255);
        return 0xFF000000 | i << 16 | i << 8 | i;
    }

    private float getShade(Direction direction) {
        switch (direction) {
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

    private float[] getShape(Vector3f vector3f, Vector3f vector3f2) {
        float[] fs = new float[Direction.values().length];
        fs[BlockFace.Constants.MIN_X] = vector3f.x / 16.0F;
        fs[BlockFace.Constants.MIN_Y] = vector3f.y / 16.0F;
        fs[BlockFace.Constants.MIN_Z] = vector3f.z / 16.0F;
        fs[BlockFace.Constants.MAX_X] = vector3f2.x / 16.0F;
        fs[BlockFace.Constants.MAX_Y] = vector3f2.y / 16.0F;
        fs[BlockFace.Constants.MAX_Z] = vector3f2.z / 16.0F;
        return fs;
    }

    private void bakeVertex(
        int[] is,
        int i,
        Direction direction,
        BlockElementFace blockElementFace,
        float[] fs,
        TextureAtlasSprite textureAtlasSprite,
        ModelRotation modelRotation,
        BlockElementRotation blockElementRotation,
        boolean bl,
        boolean bl2
    ) {
        Direction direction2 = modelRotation.clockwise(direction);
        int j = bl2 ? this.getShadeValue(direction2) : -1;
        BlockFace.Vertex vertex = BlockFace.byDirection(direction).getVertex(i);
        Vector3f vector3f = new Vector3f(fs[vertex.x], fs[vertex.y], fs[vertex.z]);
        this.applyElementRotation(vector3f, blockElementRotation);
        int k = this.applyModelRotation(vector3f, direction, i, modelRotation, bl);
        this.fillVertex(is, k, i, vector3f, j, textureAtlasSprite, blockElementFace.textureCoords);
    }

    private void fillVertex(int[] is, int i, int j, Vector3f vector3f, int k, TextureAtlasSprite textureAtlasSprite, BlockElementTexture blockElementTexture) {
        int l = i * 7;
        is[l] = Float.floatToRawIntBits(vector3f.x);
        is[l + 1] = Float.floatToRawIntBits(vector3f.y);
        is[l + 2] = Float.floatToRawIntBits(vector3f.z);
        is[l + 3] = k;
        is[l + 4] = Float.floatToRawIntBits(textureAtlasSprite.getU(blockElementTexture.getU(j)));
        is[l + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getV(blockElementTexture.getV(j)));
    }

    private void applyElementRotation(Vector3f vector3f, BlockElementRotation blockElementRotation) {
        if (blockElementRotation != null) {
            Matrix4f matrix4f = this.identityMatrix();
            Vector3f vector3f2 = new Vector3f(0.0F, 0.0F, 0.0F);
            switch (blockElementRotation.axis) {
                case X:
                    Matrix4f.rotate(blockElementRotation.angle * (float) (Math.PI / 180.0), new Vector3f(1.0F, 0.0F, 0.0F), matrix4f, matrix4f);
                    vector3f2.set(0.0F, 1.0F, 1.0F);
                    break;
                case Y:
                    Matrix4f.rotate(blockElementRotation.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F), matrix4f, matrix4f);
                    vector3f2.set(1.0F, 0.0F, 1.0F);
                    break;
                case Z:
                    Matrix4f.rotate(blockElementRotation.angle * (float) (Math.PI / 180.0), new Vector3f(0.0F, 0.0F, 1.0F), matrix4f, matrix4f);
                    vector3f2.set(1.0F, 1.0F, 0.0F);
            }

            if (blockElementRotation.rescale) {
                if (Math.abs(blockElementRotation.angle) == 22.5F) {
                    vector3f2.scale(SCALE_22_5_DEGREES);
                } else {
                    vector3f2.scale(SCALE_45_DEGREES);
                }

                Vector3f.add(vector3f2, new Vector3f(1.0F, 1.0F, 1.0F), vector3f2);
            } else {
                vector3f2.set(1.0F, 1.0F, 1.0F);
            }

            this.rotateVertex(vector3f, new Vector3f(blockElementRotation.origin), matrix4f, vector3f2);
        }
    }

    public int applyModelRotation(Vector3f vector3f, Direction direction, int i, ModelRotation modelRotation, boolean bl) {
        if (modelRotation == ModelRotation.X0_Y0) {
            return i;
        }

        this.rotateVertex(vector3f, new Vector3f(0.5F, 0.5F, 0.5F), modelRotation.getRotationVector(), new Vector3f(1.0F, 1.0F, 1.0F));
        return modelRotation.apply(direction, i);
    }

    private void rotateVertex(Vector3f vector3f, Vector3f vector3f2, Matrix4f matrix4f, Vector3f vector3f3) {
        Vector4f vector4f = new Vector4f(vector3f.x - vector3f2.x, vector3f.y - vector3f2.y, vector3f.z - vector3f2.z, 1.0F);
        Matrix4f.transform(matrix4f, vector4f, vector4f);
        vector4f.x = vector4f.x * vector3f3.x;
        vector4f.y = vector4f.y * vector3f3.y;
        vector4f.z = vector4f.z * vector3f3.z;
        vector3f.set(vector4f.x + vector3f2.x, vector4f.y + vector3f2.y, vector4f.z + vector3f2.z);
    }

    private Matrix4f identityMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.setIdentity();
        return matrix4f;
    }

    public static Direction getFacing(int[] is) {
        Vector3f vector3f = new Vector3f(Float.intBitsToFloat(is[0]), Float.intBitsToFloat(is[1]), Float.intBitsToFloat(is[2]));
        Vector3f vector3f2 = new Vector3f(Float.intBitsToFloat(is[7]), Float.intBitsToFloat(is[8]), Float.intBitsToFloat(is[9]));
        Vector3f vector3f3 = new Vector3f(Float.intBitsToFloat(is[14]), Float.intBitsToFloat(is[15]), Float.intBitsToFloat(is[16]));
        Vector3f vector3f4 = new Vector3f();
        Vector3f vector3f5 = new Vector3f();
        Vector3f vector3f6 = new Vector3f();
        Vector3f.sub(vector3f, vector3f2, vector3f4);
        Vector3f.sub(vector3f3, vector3f2, vector3f5);
        Vector3f.cross(vector3f5, vector3f4, vector3f6);
        float f = (float)Math.sqrt(vector3f6.x * vector3f6.x + vector3f6.y * vector3f6.y + vector3f6.z * vector3f6.z);
        vector3f6.x /= f;
        vector3f6.y /= f;
        vector3f6.z /= f;
        Direction direction = null;
        float g = 0.0F;

        for (Direction direction2 : Direction.values()) {
            Vec3i vec3i = direction2.getNormal();
            Vector3f vector3f7 = new Vector3f(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            float h = Vector3f.dot(vector3f6, vector3f7);
            if (h >= 0.0F && h > g) {
                g = h;
                direction = direction2;
            }
        }

        return direction == null ? Direction.UP : direction;
    }

    public void calculateTextureCoords(int[] is, Direction direction, BlockElementTexture blockElementTexture, TextureAtlasSprite textureAtlasSprite) {
        for (int i = 0; i < 4; i++) {
            this.calculateTextureCoords(i, is, direction, blockElementTexture, textureAtlasSprite);
        }
    }

    private void calculateWinding(int[] is, Direction direction) {
        int[] js = new int[is.length];
        System.arraycopy(is, 0, js, 0, is.length);
        float[] fs = new float[Direction.values().length];
        fs[BlockFace.Constants.MIN_X] = 999.0F;
        fs[BlockFace.Constants.MIN_Y] = 999.0F;
        fs[BlockFace.Constants.MIN_Z] = 999.0F;
        fs[BlockFace.Constants.MAX_X] = -999.0F;
        fs[BlockFace.Constants.MAX_Y] = -999.0F;
        fs[BlockFace.Constants.MAX_Z] = -999.0F;

        for (int i = 0; i < 4; i++) {
            int j = 7 * i;
            float f = Float.intBitsToFloat(js[j]);
            float g = Float.intBitsToFloat(js[j + 1]);
            float h = Float.intBitsToFloat(js[j + 2]);
            if (f < fs[BlockFace.Constants.MIN_X]) {
                fs[BlockFace.Constants.MIN_X] = f;
            }

            if (g < fs[BlockFace.Constants.MIN_Y]) {
                fs[BlockFace.Constants.MIN_Y] = g;
            }

            if (h < fs[BlockFace.Constants.MIN_Z]) {
                fs[BlockFace.Constants.MIN_Z] = h;
            }

            if (f > fs[BlockFace.Constants.MAX_X]) {
                fs[BlockFace.Constants.MAX_X] = f;
            }

            if (g > fs[BlockFace.Constants.MAX_Y]) {
                fs[BlockFace.Constants.MAX_Y] = g;
            }

            if (h > fs[BlockFace.Constants.MAX_Z]) {
                fs[BlockFace.Constants.MAX_Z] = h;
            }
        }

        BlockFace blockFace = BlockFace.byDirection(direction);

        for (int k = 0; k < 4; k++) {
            int l = 7 * k;
            BlockFace.Vertex vertex = blockFace.getVertex(k);
            float m = fs[vertex.x];
            float n = fs[vertex.y];
            float o = fs[vertex.z];
            is[l] = Float.floatToRawIntBits(m);
            is[l + 1] = Float.floatToRawIntBits(n);
            is[l + 2] = Float.floatToRawIntBits(o);

            for (int p = 0; p < 4; p++) {
                int q = 7 * p;
                float r = Float.intBitsToFloat(js[q]);
                float s = Float.intBitsToFloat(js[q + 1]);
                float t = Float.intBitsToFloat(js[q + 2]);
                if (MathHelper.equalsApproximate(m, r) && MathHelper.equalsApproximate(n, s) && MathHelper.equalsApproximate(o, t)) {
                    is[l + 4] = js[q + 4];
                    is[l + 4 + 1] = js[q + 4 + 1];
                }
            }
        }
    }

    private void calculateTextureCoords(int i, int[] is, Direction direction, BlockElementTexture blockElementTexture, TextureAtlasSprite textureAtlasSprite) {
        int j = 7 * i;
        float f = Float.intBitsToFloat(is[j]);
        float g = Float.intBitsToFloat(is[j + 1]);
        float h = Float.intBitsToFloat(is[j + 2]);
        if (f < -0.1F || f >= 1.1F) {
            f -= MathHelper.floor(f);
        }

        if (g < -0.1F || g >= 1.1F) {
            g -= MathHelper.floor(g);
        }

        if (h < -0.1F || h >= 1.1F) {
            h -= MathHelper.floor(h);
        }

        float k = 0.0F;
        float l = 0.0F;
        switch (direction) {
            case DOWN:
                k = f * 16.0F;
                l = (1.0F - h) * 16.0F;
                break;
            case UP:
                k = f * 16.0F;
                l = h * 16.0F;
                break;
            case NORTH:
                k = (1.0F - f) * 16.0F;
                l = (1.0F - g) * 16.0F;
                break;
            case SOUTH:
                k = f * 16.0F;
                l = (1.0F - g) * 16.0F;
                break;
            case WEST:
                k = h * 16.0F;
                l = (1.0F - g) * 16.0F;
                break;
            case EAST:
                k = (1.0F - h) * 16.0F;
                l = (1.0F - g) * 16.0F;
        }

        int m = blockElementTexture.reverseIndex(i) * 7;
        is[m + 4] = Float.floatToRawIntBits(textureAtlasSprite.getU(k));
        is[m + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getV(l));
    }
}

