package com.mojang.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Vec3i;
import net.minecraft.util.FastColor;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public interface VertexConsumer {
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

    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int packedLight, int packedOverlay) {
        this.putBulkData(
            pose,
            quad,
            new float[]{1.0F, 1.0F, 1.0F, 1.0F},
            red,
            green,
            blue,
            alpha,
            new int[]{packedLight, packedLight, packedLight, packedLight},
            packedOverlay,
            false
        );
    }

    default void putBulkData(
        PoseStack.Pose pose, BakedQuad quad, float[] brightness, float red, float green, float blue, float alpha, int[] lightmap, int packedOverlay, boolean bl
    ) {
        float[] fs = new float[]{brightness[0], brightness[1], brightness[2], brightness[3]};
        int[] is = new int[]{lightmap[0], lightmap[1], lightmap[2], lightmap[3]};
        int[] js = quad.getVertices();
        Vec3i vec3i = quad.getDirection().getNormal();
        Matrix4f matrix4f = pose.pose();
        Vector3f vector3f = pose.transformNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ(), new Vector3f());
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
                if (bl) {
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
                Vector4f vector4f = matrix4f.transform(new Vector4f(f, g, h, 1.0F));
                this.vertex(vector4f.x(), vector4f.y(), vector4f.z(), o, p, q, alpha, v, w, packedOverlay, u, vector3f.x(), vector3f.y(), vector3f.z());
            }
        }
    }

    default VertexConsumer vertex(PoseStack.Pose pose, float x, float y, float z) {
        return this.vertex(pose.pose(), x, y, z);
    }

    default VertexConsumer vertex(Matrix4f matrix, float x, float y, float z) {
        Vector3f vector3f = matrix.transformPosition(x, y, z, new Vector3f());
        return this.vertex(vector3f.x(), vector3f.y(), vector3f.z());
    }

    default VertexConsumer normal(PoseStack.Pose pose, float x, float y, float z) {
        Vector3f vector3f = pose.transformNormal(x, y, z, new Vector3f());
        return this.normal(vector3f.x(), vector3f.y(), vector3f.z());
    }
}

