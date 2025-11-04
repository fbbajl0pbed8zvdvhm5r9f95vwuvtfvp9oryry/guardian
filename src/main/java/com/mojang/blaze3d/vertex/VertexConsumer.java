package com.mojang.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public interface VertexConsumer {
    VertexConsumer addVertex(float x, float y, float z);

    VertexConsumer setColor(int r, int g, int b, int a);

    VertexConsumer setColor(int color);

    VertexConsumer setUv(float u, float v);

    VertexConsumer setUv1(int u, int v);

    VertexConsumer setUv2(int u, int v);

    VertexConsumer setNormal(float x, float y, float z);

    VertexConsumer setLineWidth(float width);

    default void addVertex(
        final float x,
        final float y,
        final float z,
        final int color,
        final float u,
        final float v,
        final int overlayCoords,
        final int lightCoords,
        final float nx,
        final float ny,
        final float nz
    ) {
        this.addVertex(x, y, z);
        this.setColor(color);
        this.setUv(u, v);
        this.setOverlay(overlayCoords);
        this.setLight(lightCoords);
        this.setNormal(nx, ny, nz);
    }

    default VertexConsumer setColor(final float r, final float g, final float b, final float a) {
        return this.setColor((int)(r * 255.0F), (int)(g * 255.0F), (int)(b * 255.0F), (int)(a * 255.0F));
    }

    default VertexConsumer setLight(final int packedLightCoords) {
        return this.setUv2(packedLightCoords & 65535, packedLightCoords >> 16 & 65535);
    }

    default VertexConsumer setOverlay(final int packedOverlayCoords) {
        return this.setUv1(packedOverlayCoords & 65535, packedOverlayCoords >> 16 & 65535);
    }

    default void putBulkData(
        final PoseStack.Pose pose,
        final BakedQuad quad,
        final float r,
        final float g,
        final float b,
        final float a,
        final int lightCoords,
        final int overlayCoords
    ) {
        this.putBulkData(
            pose, quad, new float[]{1.0F, 1.0F, 1.0F, 1.0F}, r, g, b, a, new int[]{lightCoords, lightCoords, lightCoords, lightCoords}, overlayCoords, false
        );
    }

    default void putBulkData(
        final PoseStack.Pose pose,
        final BakedQuad quad,
        final float[] brightness,
        final float r,
        final float g,
        final float b,
        final float a,
        final int[] lightmapCoord,
        final int overlayCoords,
        final boolean useQuadColor
    ) {
        int[] data = quad.vertices();
        Vector3fc normalVec = quad.direction().getUnitVec3f();
        Matrix4f matrix = pose.pose();
        Vector3f normal = pose.transformNormal(normalVec, new Vector3f());
        int integerSize = 8;
        int vertices = data.length / 8;
        int alpha = (int)(a * 255.0F);
        int lightEmission = quad.lightEmission();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer quadBuffer = stack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
            IntBuffer quadIntBuffer = quadBuffer.asIntBuffer();

            for (int vertex = 0; vertex < vertices; vertex++) {
                quadIntBuffer.clear();
                quadIntBuffer.put(data, vertex * 8, 8);
                float x = quadBuffer.getFloat(0);
                float y = quadBuffer.getFloat(4);
                float z = quadBuffer.getFloat(8);
                float r1;
                float g1;
                float b1;
                if (useQuadColor) {
                    float ro = quadBuffer.get(12) & 0xFF;
                    float go = quadBuffer.get(13) & 0xFF;
                    float bo = quadBuffer.get(14) & 0xFF;
                    r1 = ro * brightness[vertex] * r;
                    g1 = go * brightness[vertex] * g;
                    b1 = bo * brightness[vertex] * b;
                } else {
                    r1 = brightness[vertex] * r * 255.0F;
                    g1 = brightness[vertex] * g * 255.0F;
                    b1 = brightness[vertex] * b * 255.0F;
                }

                int color = ARGB.color(alpha, (int)r1, (int)g1, (int)b1);
                int light = LightTexture.lightCoordsWithEmission(lightmapCoord[vertex], lightEmission);
                float u = quadBuffer.getFloat(16);
                float v = quadBuffer.getFloat(20);
                Vector3f pos = matrix.transformPosition(x, y, z, new Vector3f());
                this.addVertex(pos.x(), pos.y(), pos.z(), color, u, v, overlayCoords, light, normal.x(), normal.y(), normal.z());
            }
        }
    }

    default VertexConsumer addVertex(final Vector3fc position) {
        return this.addVertex(position.x(), position.y(), position.z());
    }

    default VertexConsumer addVertex(final PoseStack.Pose pose, final Vector3f position) {
        return this.addVertex(pose, position.x(), position.y(), position.z());
    }

    default VertexConsumer addVertex(final PoseStack.Pose pose, final float x, final float y, final float z) {
        return this.addVertex(pose.pose(), x, y, z);
    }

    default VertexConsumer addVertex(final Matrix4fc pose, final float x, final float y, final float z) {
        Vector3f pos = pose.transformPosition(x, y, z, new Vector3f());
        return this.addVertex(pos.x(), pos.y(), pos.z());
    }

    default VertexConsumer addVertexWith2DPose(final Matrix3x2fc pose, final float x, final float y) {
        Vector2f pos = pose.transformPosition(x, y, new Vector2f());
        return this.addVertex(pos.x(), pos.y(), 0.0F);
    }

    default VertexConsumer setNormal(final PoseStack.Pose pose, final float x, final float y, final float z) {
        Vector3f normal = pose.transformNormal(x, y, z, new Vector3f());
        return this.setNormal(normal.x(), normal.y(), normal.z());
    }

    default VertexConsumer setNormal(final PoseStack.Pose pose, final Vector3f normal) {
        return this.setNormal(pose, normal.x(), normal.y(), normal.z());
    }
}

