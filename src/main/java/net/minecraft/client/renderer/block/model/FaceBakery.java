package net.minecraft.client.renderer.block.model;

import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Transformation;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockMath;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class FaceBakery {
    public static final int VERTEX_INT_SIZE = 8;
    private static final float RESCALE_22_5 = 1.0F / (float)Math.cos((float) (Math.PI / 8)) - 1.0F;
    private static final float RESCALE_45 = 1.0F / (float)Math.cos((float) (Math.PI / 4)) - 1.0F;
    public static final int VERTEX_COUNT = 4;
    private static final int COLOR_INDEX = 3;
    public static final int UV_INDEX = 4;

    public BakedQuad bakeQuad(
        Vector3f posFrom,
        Vector3f posTo,
        BlockElementFace face,
        TextureAtlasSprite sprite,
        Direction facing,
        ModelState transform,
        @Nullable BlockElementRotation partRotation,
        boolean shade,
        ResourceLocation modelLocation
    ) {
        BlockFaceUV blockFaceUV = face.uv;
        if (transform.isUvLocked()) {
            blockFaceUV = recomputeUVs(face.uv, facing, transform.getRotation(), modelLocation);
        }

        float[] fs = new float[blockFaceUV.uvs.length];
        System.arraycopy(blockFaceUV.uvs, 0, fs, 0, fs.length);
        float f = sprite.uvShrinkRatio();
        float g = (blockFaceUV.uvs[0] + blockFaceUV.uvs[0] + blockFaceUV.uvs[2] + blockFaceUV.uvs[2]) / 4.0F;
        float h = (blockFaceUV.uvs[1] + blockFaceUV.uvs[1] + blockFaceUV.uvs[3] + blockFaceUV.uvs[3]) / 4.0F;
        blockFaceUV.uvs[0] = Mth.lerp(f, blockFaceUV.uvs[0], g);
        blockFaceUV.uvs[2] = Mth.lerp(f, blockFaceUV.uvs[2], g);
        blockFaceUV.uvs[1] = Mth.lerp(f, blockFaceUV.uvs[1], h);
        blockFaceUV.uvs[3] = Mth.lerp(f, blockFaceUV.uvs[3], h);
        int[] is = this.makeVertices(blockFaceUV, sprite, facing, this.setupShape(posFrom, posTo), transform.getRotation(), partRotation, shade);
        Direction direction = calculateFacing(is);
        System.arraycopy(fs, 0, blockFaceUV.uvs, 0, fs.length);
        if (partRotation == null) {
            this.recalculateWinding(is, direction);
        }

        return new BakedQuad(is, face.tintIndex, direction, sprite, shade);
    }

    public static BlockFaceUV recomputeUVs(BlockFaceUV blockFaceUV, Direction facing, Transformation modelRotation, ResourceLocation modelLocation) {
        Matrix4f matrix4f = BlockMath.getUVLockTransform(modelRotation, facing, () -> "Unable to resolve UVLock for model: " + modelLocation).getMatrix();
        float f = blockFaceUV.getU(blockFaceUV.getReverseIndex(0));
        float g = blockFaceUV.getV(blockFaceUV.getReverseIndex(0));
        Vector4f vector4f = new Vector4f(f / 16.0F, g / 16.0F, 0.0F, 1.0F);
        vector4f.transform(matrix4f);
        float h = 16.0F * vector4f.x();
        float i = 16.0F * vector4f.y();
        float j = blockFaceUV.getU(blockFaceUV.getReverseIndex(2));
        float k = blockFaceUV.getV(blockFaceUV.getReverseIndex(2));
        Vector4f vector4f2 = new Vector4f(j / 16.0F, k / 16.0F, 0.0F, 1.0F);
        vector4f2.transform(matrix4f);
        float l = 16.0F * vector4f2.x();
        float m = 16.0F * vector4f2.y();
        float n;
        float o;
        if (Math.signum(j - f) == Math.signum(l - h)) {
            n = h;
            o = l;
        } else {
            n = l;
            o = h;
        }

        float r;
        float s;
        if (Math.signum(k - g) == Math.signum(m - i)) {
            r = i;
            s = m;
        } else {
            r = m;
            s = i;
        }

        float v = (float)Math.toRadians(blockFaceUV.rotation);
        Vector3f vector3f = new Vector3f(Mth.cos(v), Mth.sin(v), 0.0F);
        Matrix3f matrix3f = new Matrix3f(matrix4f);
        vector3f.transform(matrix3f);
        int w = Math.floorMod(-((int)Math.round(Math.toDegrees(Math.atan2(vector3f.y(), vector3f.x())) / 90.0)) * 90, 360);
        return new BlockFaceUV(new float[]{n, r, o, s}, w);
    }

    private int[] makeVertices(
        BlockFaceUV uvs,
        TextureAtlasSprite sprite,
        Direction orientation,
        float[] posDiv16,
        Transformation rotation,
        @Nullable BlockElementRotation partRotation,
        boolean shade
    ) {
        int[] is = new int[32];

        for (int i = 0; i < 4; i++) {
            this.bakeVertex(is, i, orientation, uvs, posDiv16, sprite, rotation, partRotation, shade);
        }

        return is;
    }

    private float[] setupShape(Vector3f pos1, Vector3f pos2) {
        float[] fs = new float[Direction.values().length];
        fs[FaceInfo.Constants.MIN_X] = pos1.x() / 16.0F;
        fs[FaceInfo.Constants.MIN_Y] = pos1.y() / 16.0F;
        fs[FaceInfo.Constants.MIN_Z] = pos1.z() / 16.0F;
        fs[FaceInfo.Constants.MAX_X] = pos2.x() / 16.0F;
        fs[FaceInfo.Constants.MAX_Y] = pos2.y() / 16.0F;
        fs[FaceInfo.Constants.MAX_Z] = pos2.z() / 16.0F;
        return fs;
    }

    private void bakeVertex(
        int[] vertexData,
        int vertexIndex,
        Direction facing,
        BlockFaceUV blockFaceUV,
        float[] posDiv16,
        TextureAtlasSprite sprite,
        Transformation rotation,
        @Nullable BlockElementRotation partRotation,
        boolean shade
    ) {
        FaceInfo.VertexInfo vertexInfo = FaceInfo.fromFacing(facing).getVertexInfo(vertexIndex);
        Vector3f vector3f = new Vector3f(posDiv16[vertexInfo.xFace], posDiv16[vertexInfo.yFace], posDiv16[vertexInfo.zFace]);
        this.applyElementRotation(vector3f, partRotation);
        this.applyModelRotation(vector3f, rotation);
        this.fillVertex(vertexData, vertexIndex, vector3f, sprite, blockFaceUV);
    }

    private void fillVertex(int[] vertexData, int vertexIndex, Vector3f vector, TextureAtlasSprite sprite, BlockFaceUV blockFaceUV) {
        int i = vertexIndex * 8;
        vertexData[i] = Float.floatToRawIntBits(vector.x());
        vertexData[i + 1] = Float.floatToRawIntBits(vector.y());
        vertexData[i + 2] = Float.floatToRawIntBits(vector.z());
        vertexData[i + 3] = -1;
        vertexData[i + 4] = Float.floatToRawIntBits(sprite.getU(blockFaceUV.getU(vertexIndex)));
        vertexData[i + 4 + 1] = Float.floatToRawIntBits(sprite.getV(blockFaceUV.getV(vertexIndex)));
    }

    private void applyElementRotation(Vector3f vec, @Nullable BlockElementRotation partRotation) {
        if (partRotation != null) {
            Vector3f vector3f;
            Vector3f vector3f2;
            switch (partRotation.axis) {
                case X:
                    vector3f = Vector3f.XP;
                    vector3f2 = new Vector3f(0.0F, 1.0F, 1.0F);
                    break;
                case Y:
                    vector3f = Vector3f.YP;
                    vector3f2 = new Vector3f(1.0F, 0.0F, 1.0F);
                    break;
                case Z:
                    vector3f = Vector3f.ZP;
                    vector3f2 = new Vector3f(1.0F, 1.0F, 0.0F);
                    break;
                default:
                    throw new IllegalArgumentException("There are only 3 axes");
            }

            Quaternion quaternion = vector3f.rotationDegrees(partRotation.angle);
            if (partRotation.rescale) {
                if (Math.abs(partRotation.angle) == 22.5F) {
                    vector3f2.mul(RESCALE_22_5);
                } else {
                    vector3f2.mul(RESCALE_45);
                }

                vector3f2.add(1.0F, 1.0F, 1.0F);
            } else {
                vector3f2.set(1.0F, 1.0F, 1.0F);
            }

            this.rotateVertexBy(vec, partRotation.origin.copy(), new Matrix4f(quaternion), vector3f2);
        }
    }

    public void applyModelRotation(Vector3f pos, Transformation transform) {
        if (transform != Transformation.identity()) {
            this.rotateVertexBy(pos, new Vector3f(0.5F, 0.5F, 0.5F), transform.getMatrix(), new Vector3f(1.0F, 1.0F, 1.0F));
        }
    }

    private void rotateVertexBy(Vector3f pos, Vector3f origin, Matrix4f transform, Vector3f scale) {
        Vector4f vector4f = new Vector4f(pos.x() - origin.x(), pos.y() - origin.y(), pos.z() - origin.z(), 1.0F);
        vector4f.transform(transform);
        vector4f.mul(scale);
        pos.set(vector4f.x() + origin.x(), vector4f.y() + origin.y(), vector4f.z() + origin.z());
    }

    public static Direction calculateFacing(int[] faceData) {
        Vector3f vector3f = new Vector3f(Float.intBitsToFloat(faceData[0]), Float.intBitsToFloat(faceData[1]), Float.intBitsToFloat(faceData[2]));
        Vector3f vector3f2 = new Vector3f(Float.intBitsToFloat(faceData[8]), Float.intBitsToFloat(faceData[9]), Float.intBitsToFloat(faceData[10]));
        Vector3f vector3f3 = new Vector3f(Float.intBitsToFloat(faceData[16]), Float.intBitsToFloat(faceData[17]), Float.intBitsToFloat(faceData[18]));
        Vector3f vector3f4 = vector3f.copy();
        vector3f4.sub(vector3f2);
        Vector3f vector3f5 = vector3f3.copy();
        vector3f5.sub(vector3f2);
        Vector3f vector3f6 = vector3f5.copy();
        vector3f6.cross(vector3f4);
        vector3f6.normalize();
        Direction direction = null;
        float f = 0.0F;

        for (Direction direction2 : Direction.values()) {
            Vec3i vec3i = direction2.getNormal();
            Vector3f vector3f7 = new Vector3f(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            float g = vector3f6.dot(vector3f7);
            if (g >= 0.0F && g > f) {
                f = g;
                direction = direction2;
            }
        }

        return direction == null ? Direction.UP : direction;
    }

    private void recalculateWinding(int[] vertexData, Direction direction) {
        int[] is = new int[vertexData.length];
        System.arraycopy(vertexData, 0, is, 0, vertexData.length);
        float[] fs = new float[Direction.values().length];
        fs[FaceInfo.Constants.MIN_X] = 999.0F;
        fs[FaceInfo.Constants.MIN_Y] = 999.0F;
        fs[FaceInfo.Constants.MIN_Z] = 999.0F;
        fs[FaceInfo.Constants.MAX_X] = -999.0F;
        fs[FaceInfo.Constants.MAX_Y] = -999.0F;
        fs[FaceInfo.Constants.MAX_Z] = -999.0F;

        for (int i = 0; i < 4; i++) {
            int j = 8 * i;
            float f = Float.intBitsToFloat(is[j]);
            float g = Float.intBitsToFloat(is[j + 1]);
            float h = Float.intBitsToFloat(is[j + 2]);
            if (f < fs[FaceInfo.Constants.MIN_X]) {
                fs[FaceInfo.Constants.MIN_X] = f;
            }

            if (g < fs[FaceInfo.Constants.MIN_Y]) {
                fs[FaceInfo.Constants.MIN_Y] = g;
            }

            if (h < fs[FaceInfo.Constants.MIN_Z]) {
                fs[FaceInfo.Constants.MIN_Z] = h;
            }

            if (f > fs[FaceInfo.Constants.MAX_X]) {
                fs[FaceInfo.Constants.MAX_X] = f;
            }

            if (g > fs[FaceInfo.Constants.MAX_Y]) {
                fs[FaceInfo.Constants.MAX_Y] = g;
            }

            if (h > fs[FaceInfo.Constants.MAX_Z]) {
                fs[FaceInfo.Constants.MAX_Z] = h;
            }
        }

        FaceInfo faceInfo = FaceInfo.fromFacing(direction);

        for (int k = 0; k < 4; k++) {
            int l = 8 * k;
            FaceInfo.VertexInfo vertexInfo = faceInfo.getVertexInfo(k);
            float m = fs[vertexInfo.xFace];
            float n = fs[vertexInfo.yFace];
            float o = fs[vertexInfo.zFace];
            vertexData[l] = Float.floatToRawIntBits(m);
            vertexData[l + 1] = Float.floatToRawIntBits(n);
            vertexData[l + 2] = Float.floatToRawIntBits(o);

            for (int p = 0; p < 4; p++) {
                int q = 8 * p;
                float r = Float.intBitsToFloat(is[q]);
                float s = Float.intBitsToFloat(is[q + 1]);
                float t = Float.intBitsToFloat(is[q + 2]);
                if (Mth.equal(m, r) && Mth.equal(n, s) && Mth.equal(o, t)) {
                    vertexData[l + 4] = is[q + 4];
                    vertexData[l + 4 + 1] = is[q + 4 + 1];
                }
            }
        }
    }
}

