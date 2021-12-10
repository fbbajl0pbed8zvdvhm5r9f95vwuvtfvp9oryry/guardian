package com.mojang.blaze3d.vertex;

import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Vec3i;
import net.minecraft.util.FastColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public interface VertexConsumer {
    Logger LOGGER = LogManager.getLogger();

    VertexConsumer vertex(double x, double y, double z);

    VertexConsumer color(int red, int green, int blue, int alpha);

    VertexConsumer uv(float u, float v);

    VertexConsumer overlayCoords(int u, int v);

    VertexConsumer uv2(int u, int v);

    VertexConsumer normal(float x, float y, float z);

    void endVertex();

    default void vertex(
        float x,
        float y,
        float z,
        float red,
        float green,
        float blue,
        float alpha,
        float texU,
        float texV,
        int overlayUV,
        int lightmapUV,
        float normalX,
        float normalY,
        float normalZ
    ) {
        this.vertex(x, y, z);
        this.color(red, green, blue, alpha);
        this.uv(texU, texV);
        this.overlayCoords(overlayUV);
        this.uv2(lightmapUV);
        this.normal(normalX, normalY, normalZ);
        this.endVertex();
    }

    void defaultColor(int defaultR, int defaultG, int defaultB, int defaultA);

    void unsetDefaultColor();

    default VertexConsumer color(float red, float green, float blue, float alpha) {
        return this.color((int)(red * 255.0F), (int)(green * 255.0F), (int)(blue * 255.0F), (int)(alpha * 255.0F));
    }

    default VertexConsumer color(int colorARGB) {
        return this.color(
            FastColor.ARGB32.red(colorARGB), FastColor.ARGB32.green(colorARGB), FastColor.ARGB32.blue(colorARGB), FastColor.ARGB32.alpha(colorARGB)
        );
    }

    default VertexConsumer uv2(int lightmapUV) {
        return this.uv2(lightmapUV & 65535, lightmapUV >> 16 & 65535);
    }

    default VertexConsumer overlayCoords(int overlayUV) {
        return this.overlayCoords(overlayUV & 65535, overlayUV >> 16 & 65535);
    }

    default void putBulkData(PoseStack.Pose poseEntry, BakedQuad quad, float red, float green, float blue, int combinedLight, int combinedOverlay) {
        this.putBulkData(
            poseEntry,
            quad,
            new float[]{1.0F, 1.0F, 1.0F, 1.0F},
            red,
            green,
            blue,
            new int[]{combinedLight, combinedLight, combinedLight, combinedLight},
            combinedOverlay,
            false
        );
    }

    default void putBulkData(
        PoseStack.Pose poseEntry,
        BakedQuad quad,
        float[] colorMuls,
        float red,
        float green,
        float blue,
        int[] combinedLights,
        int combinedOverlay,
        boolean mulColor
    ) {
        float[] fs = new float[]{colorMuls[0], colorMuls[1], colorMuls[2], colorMuls[3]};
        int[] is = new int[]{combinedLights[0], combinedLights[1], combinedLights[2], combinedLights[3]};
        int[] js = quad.getVertices();
        Vec3i vec3i = quad.getDirection().getNormal();
        Vector3f vector3f = new Vector3f(vec3i.getX(), vec3i.getY(), vec3i.getZ());
        Matrix4f matrix4f = poseEntry.pose();
        vector3f.transform(poseEntry.normal());
        int i = 8;
        int j = js.length / 8;

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer byteBuffer = memoryStack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
            IntBuffer intBuffer = byteBuffer.asIntBuffer();

            for (int k = 0; k < j; k++) {
                intBuffer.clear();
                intBuffer.put(js, k * 8, 8);
                float f = byteBuffer.getFloat(0);
                float g = byteBuffer.getFloat(4);
                float h = byteBuffer.getFloat(8);
                float o;
                float p;
                float q;
                if (mulColor) {
                    float l = (byteBuffer.get(12) & 0xFF) / 255.0F;
                    float m = (byteBuffer.get(13) & 0xFF) / 255.0F;
                    float n = (byteBuffer.get(14) & 0xFF) / 255.0F;
                    o = l * fs[k] * red;
                    p = m * fs[k] * green;
                    q = n * fs[k] * blue;
                } else {
                    o = fs[k] * red;
                    p = fs[k] * green;
                    q = fs[k] * blue;
                }

                int u = is[k];
                float v = byteBuffer.getFloat(16);
                float w = byteBuffer.getFloat(20);
                Vector4f vector4f = new Vector4f(f, g, h, 1.0F);
                vector4f.transform(matrix4f);
                this.vertex(vector4f.x(), vector4f.y(), vector4f.z(), o, p, q, 1.0F, v, w, combinedOverlay, u, vector3f.x(), vector3f.y(), vector3f.z());
            }
        }
    }

    default VertexConsumer vertex(Matrix4f matrix, float x, float y, float z) {
        Vector4f vector4f = new Vector4f(x, y, z, 1.0F);
        vector4f.transform(matrix);
        return this.vertex(vector4f.x(), vector4f.y(), vector4f.z());
    }

    default VertexConsumer normal(Matrix3f matrix, float x, float y, float z) {
        Vector3f vector3f = new Vector3f(x, y, z);
        vector3f.transform(matrix);
        return this.normal(vector3f.x(), vector3f.y(), vector3f.z());
    }
}

