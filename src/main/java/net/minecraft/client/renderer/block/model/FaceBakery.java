package net.minecraft.client.renderer.block.model;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.math.MatrixUtil;
import com.mojang.math.Quadrant;
import com.mojang.math.Transformation;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class FaceBakery {
    public static final int VERTEX_INT_SIZE = 8;
    public static final int VERTEX_COUNT = 4;
    private static final int COLOR_INDEX = 3;
    public static final int UV_INDEX = 4;
    private static final Vector3fc BLOCK_MIDDLE = new Vector3f(0.5F, 0.5F, 0.5F);

    @VisibleForTesting
    static BlockElementFace.UVs defaultFaceUV(final Vector3fc from, final Vector3fc to, final Direction facing) {
        return switch (facing) {
            case DOWN -> new BlockElementFace.UVs(from.x(), 16.0F - to.z(), to.x(), 16.0F - from.z());
            case UP -> new BlockElementFace.UVs(from.x(), from.z(), to.x(), to.z());
            case NORTH -> new BlockElementFace.UVs(16.0F - to.x(), 16.0F - to.y(), 16.0F - from.x(), 16.0F - from.y());
            case SOUTH -> new BlockElementFace.UVs(from.x(), 16.0F - to.y(), to.x(), 16.0F - from.y());
            case WEST -> new BlockElementFace.UVs(from.z(), 16.0F - to.y(), to.z(), 16.0F - from.y());
            case EAST -> new BlockElementFace.UVs(16.0F - to.z(), 16.0F - to.y(), 16.0F - from.z(), 16.0F - from.y());
        };
    }

    public static BakedQuad bakeQuad(
        final Vector3fc from,
        final Vector3fc to,
        final BlockElementFace face,
        final TextureAtlasSprite icon,
        final Direction facing,
        final ModelState modelState,
        final @Nullable BlockElementRotation elementRotation,
        final boolean shade,
        final int lightEmission
    ) {
        BlockElementFace.UVs uvs = face.uvs();
        if (uvs == null) {
            uvs = defaultFaceUV(from, to, facing);
        }

        uvs = shrinkUVs(icon, uvs);
        Matrix4fc uvTransform = modelState.inverseFaceTransformation(facing);
        int[] vertices = makeVertices(uvs, face.rotation(), uvTransform, icon, facing, setupShape(from, to), modelState.transformation(), elementRotation);
        Direction finalDirection = calculateFacing(vertices);
        if (elementRotation == null) {
            recalculateWinding(vertices, finalDirection);
        }

        return new BakedQuad(vertices, face.tintIndex(), finalDirection, icon, shade, lightEmission);
    }

    private static BlockElementFace.UVs shrinkUVs(final TextureAtlasSprite icon, final BlockElementFace.UVs current) {
        float minU = current.minU();
        float minV = current.minV();
        float maxU = current.maxU();
        float maxV = current.maxV();
        return new BlockElementFace.UVs(minU, minV, maxU, maxV);
    }

    private static int[] makeVertices(
        final BlockElementFace.UVs uvs,
        final Quadrant uvRotation,
        final Matrix4fc uvTransform,
        final TextureAtlasSprite icon,
        final Direction facing,
        final float[] shape,
        final Transformation rotation,
        final @Nullable BlockElementRotation elementRotation
    ) {
        FaceInfo faceInfo = FaceInfo.fromFacing(facing);
        int[] vertexData = new int[32];

        for (int i = 0; i < 4; i++) {
            bakeVertex(vertexData, i, faceInfo, uvs, uvRotation, uvTransform, shape, icon, rotation, elementRotation);
        }

        return vertexData;
    }

    private static float[] setupShape(final Vector3fc from, final Vector3fc to) {
        float[] shape = new float[Direction.values().length];
        shape[FaceInfo.Constants.MIN_X] = from.x() / 16.0F;
        shape[FaceInfo.Constants.MIN_Y] = from.y() / 16.0F;
        shape[FaceInfo.Constants.MIN_Z] = from.z() / 16.0F;
        shape[FaceInfo.Constants.MAX_X] = to.x() / 16.0F;
        shape[FaceInfo.Constants.MAX_Y] = to.y() / 16.0F;
        shape[FaceInfo.Constants.MAX_Z] = to.z() / 16.0F;
        return shape;
    }

    private static void bakeVertex(
        final int[] vertices,
        final int index,
        final FaceInfo faceInfo,
        final BlockElementFace.UVs uvs,
        final Quadrant uvRotation,
        final Matrix4fc uvTransform,
        final float[] shape,
        final TextureAtlasSprite icon,
        final Transformation rotation,
        final @Nullable BlockElementRotation elementRotation
    ) {
        FaceInfo.VertexInfo vertexInfo = faceInfo.getVertexInfo(index);
        Vector3f vertex = new Vector3f(shape[vertexInfo.xFace], shape[vertexInfo.yFace], shape[vertexInfo.zFace]);
        if (elementRotation != null) {
            rotateVertexBy(vertex, elementRotation.origin(), elementRotation.transform());
        }

        if (rotation != Transformation.identity()) {
            rotateVertexBy(vertex, BLOCK_MIDDLE, rotation.getMatrix());
        }

        float rawU = BlockElementFace.getU(uvs, uvRotation, index);
        float rawV = BlockElementFace.getV(uvs, uvRotation, index);
        float transformedV;
        float transformedU;
        if (MatrixUtil.isIdentity(uvTransform)) {
            transformedU = rawU;
            transformedV = rawV;
        } else {
            Vector3f transformedUV = uvTransform.transformPosition(new Vector3f(cornerToCenter(rawU), cornerToCenter(rawV), 0.0F));
            transformedU = centerToCorner(transformedUV.x);
            transformedV = centerToCorner(transformedUV.y);
        }

        fillVertex(vertices, index, vertex, icon, transformedU, transformedV);
    }

    private static float cornerToCenter(final float value) {
        return value - 0.5F;
    }

    private static float centerToCorner(final float value) {
        return value + 0.5F;
    }

    private static void fillVertex(final int[] vertices, final int index, final Vector3f vertex, final TextureAtlasSprite icon, final float u, final float v) {
        int startIndex = index * 8;
        vertices[startIndex] = Float.floatToRawIntBits(vertex.x());
        vertices[startIndex + 1] = Float.floatToRawIntBits(vertex.y());
        vertices[startIndex + 2] = Float.floatToRawIntBits(vertex.z());
        vertices[startIndex + 3] = -1;
        vertices[startIndex + 4] = Float.floatToRawIntBits(icon.getU(u));
        vertices[startIndex + 4 + 1] = Float.floatToRawIntBits(icon.getV(v));
    }

    private static void rotateVertexBy(final Vector3f vertex, final Vector3fc origin, final Matrix4fc transformation) {
        vertex.sub(origin);
        transformation.transformPosition(vertex);
        vertex.add(origin);
    }

    private static Direction calculateFacing(final int[] vertices) {
        Vector3f a = vectorFromData(vertices, 0);
        Vector3f b = vectorFromData(vertices, 8);
        Vector3f c = vectorFromData(vertices, 16);
        Vector3f ba = new Vector3f(a).sub(b);
        Vector3f bc = new Vector3f(c).sub(b);
        Vector3f normal = new Vector3f(bc).cross(ba).normalize();
        if (!normal.isFinite()) {
            return Direction.UP;
        }

        Direction best = null;
        float closestProduct = 0.0F;

        for (Direction candidate : Direction.values()) {
            float product = normal.dot(candidate.getUnitVec3f());
            if (product >= 0.0F && product > closestProduct) {
                closestProduct = product;
                best = candidate;
            }
        }

        return best == null ? Direction.UP : best;
    }

    private static float xFromData(final int[] vertices, final int offset) {
        return Float.intBitsToFloat(vertices[offset]);
    }

    private static float yFromData(final int[] vertices, final int offset) {
        return Float.intBitsToFloat(vertices[offset + 1]);
    }

    private static float zFromData(final int[] vertices, final int offset) {
        return Float.intBitsToFloat(vertices[offset + 2]);
    }

    private static Vector3f vectorFromData(final int[] vertices, final int offset) {
        return new Vector3f(xFromData(vertices, offset), yFromData(vertices, offset), zFromData(vertices, offset));
    }

    private static void recalculateWinding(final int[] vertices, final Direction direction) {
        int[] oldVertices = new int[vertices.length];
        System.arraycopy(vertices, 0, oldVertices, 0, vertices.length);
        float[] shape = new float[Direction.values().length];
        shape[FaceInfo.Constants.MIN_X] = 999.0F;
        shape[FaceInfo.Constants.MIN_Y] = 999.0F;
        shape[FaceInfo.Constants.MIN_Z] = 999.0F;
        shape[FaceInfo.Constants.MAX_X] = -999.0F;
        shape[FaceInfo.Constants.MAX_Y] = -999.0F;
        shape[FaceInfo.Constants.MAX_Z] = -999.0F;

        for (int i = 0; i < 4; i++) {
            int vertIndex = 8 * i;
            float x = xFromData(oldVertices, vertIndex);
            float y = yFromData(oldVertices, vertIndex);
            float z = zFromData(oldVertices, vertIndex);
            if (x < shape[FaceInfo.Constants.MIN_X]) {
                shape[FaceInfo.Constants.MIN_X] = x;
            }

            if (y < shape[FaceInfo.Constants.MIN_Y]) {
                shape[FaceInfo.Constants.MIN_Y] = y;
            }

            if (z < shape[FaceInfo.Constants.MIN_Z]) {
                shape[FaceInfo.Constants.MIN_Z] = z;
            }

            if (x > shape[FaceInfo.Constants.MAX_X]) {
                shape[FaceInfo.Constants.MAX_X] = x;
            }

            if (y > shape[FaceInfo.Constants.MAX_Y]) {
                shape[FaceInfo.Constants.MAX_Y] = y;
            }

            if (z > shape[FaceInfo.Constants.MAX_Z]) {
                shape[FaceInfo.Constants.MAX_Z] = z;
            }
        }

        FaceInfo info = FaceInfo.fromFacing(direction);

        for (int i = 0; i < 4; i++) {
            int vertIndexx = 8 * i;
            FaceInfo.VertexInfo vertInfo = info.getVertexInfo(i);
            float newX = shape[vertInfo.xFace];
            float newY = shape[vertInfo.yFace];
            float newZ = shape[vertInfo.zFace];
            vertices[vertIndexx] = Float.floatToRawIntBits(newX);
            vertices[vertIndexx + 1] = Float.floatToRawIntBits(newY);
            vertices[vertIndexx + 2] = Float.floatToRawIntBits(newZ);

            for (int oldIndex = 0; oldIndex < 4; oldIndex++) {
                int oldVertIndex = 8 * oldIndex;
                float oldX = xFromData(oldVertices, oldVertIndex);
                float oldY = yFromData(oldVertices, oldVertIndex);
                float oldZ = zFromData(oldVertices, oldVertIndex);
                if (Mth.equal(newX, oldX) && Mth.equal(newY, oldY) && Mth.equal(newZ, oldZ)) {
                    vertices[vertIndexx + 4] = oldVertices[oldVertIndex + 4];
                    vertices[vertIndexx + 4 + 1] = oldVertices[oldVertIndex + 4 + 1];
                }
            }
        }
    }

    public static void extractPositions(final int[] data, final Consumer<Vector3f> output) {
        for (int i = 0; i < 4; i++) {
            output.accept(vectorFromData(data, 8 * i));
        }
    }
}

