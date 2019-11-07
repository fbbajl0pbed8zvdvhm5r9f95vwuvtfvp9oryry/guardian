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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public interface VertexConsumer {
    Logger LOGGER = LogManager.getLogger();

    VertexConsumer vertex(double var1, double var3, double var5);

    VertexConsumer color(int var1, int var2, int var3, int var4);

    VertexConsumer uv(float var1, float var2);

    VertexConsumer overlayCoords(int var1, int var2);

    VertexConsumer uv2(int var1, int var2);

    VertexConsumer normal(float var1, float var2, float var3);

    void endVertex();

    default VertexConsumer color(float f, float g, float h, float i) {
        return this.color((int)(f * 255.0F), (int)(g * 255.0F), (int)(h * 255.0F), (int)(i * 255.0F));
    }

    default VertexConsumer uv2(int i) {
        return this.uv2(i & '\uffff', i >> 16 & '\uffff');
    }

    default VertexConsumer overlayCoords(int i) {
        return this.overlayCoords(i & '\uffff', i >> 16 & '\uffff');
    }

    default void putBulkData(PoseStack.Pose pose, BakedQuad bakedQuad, float f, float g, float h, int i, int j) {
        this.putBulkData(pose, bakedQuad, new float[]{1.0F, 1.0F, 1.0F, 1.0F}, f, g, h, new int[]{i, i, i, i}, j, false);
    }

    default void putBulkData(PoseStack.Pose pose, BakedQuad bakedQuad, float[] fs, float f, float g, float h, int[] is, int i, boolean bl) {
        int[] js = bakedQuad.getVertices();
        Vec3i vec3i = bakedQuad.getDirection().getNormal();
        Vector3f vector3f = new Vector3f((float)vec3i.getX(), (float)vec3i.getY(), (float)vec3i.getZ());
        Matrix4f matrix4f = pose.pose();
        vector3f.transform(pose.normal());
        int j = true;
        int k = js.length / 8;
        MemoryStack memoryStack = MemoryStack.stackPush();
        Throwable var17 = null;

        try {
            ByteBuffer byteBuffer = memoryStack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
            IntBuffer intBuffer = byteBuffer.asIntBuffer();

            for(int l = 0; l < k; ++l) {
                intBuffer.clear();
                intBuffer.put(js, l * 8, 8);
                float m = byteBuffer.getFloat(0);
                float n = byteBuffer.getFloat(4);
                float o = byteBuffer.getFloat(8);
                byte e;
                byte s;
                byte t;
                int u;
                if (bl) {
                    u = byteBuffer.get(12) & 255;
                    int q = byteBuffer.get(13) & 255;
                    int r = byteBuffer.get(14) & 255;
                    e = (byte)((int)((float)u * fs[l] * f));
                    s = (byte)((int)((float)q * fs[l] * g));
                    t = (byte)((int)((float)r * fs[l] * h));
                } else {
                    e = (byte)((int)(255.0F * fs[l] * f));
                    s = (byte)((int)(255.0F * fs[l] * g));
                    t = (byte)((int)(255.0F * fs[l] * h));
                }

                u = is[l];
                float v = byteBuffer.getFloat(16);
                float w = byteBuffer.getFloat(20);
                this.vertex(matrix4f, m, n, o);
                this.color(e, s, t, 255);
                this.uv(v, w);
                this.overlayCoords(i);
                this.uv2(u);
                this.normal(vector3f.x(), vector3f.y(), vector3f.z());
                this.endVertex();
            }
        } catch (Throwable var37) {
            var17 = var37;
            throw var37;
        } finally {
            if (memoryStack != null) {
                if (var17 != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable var36) {
                        var17.addSuppressed(var36);
                    }
                } else {
                    memoryStack.close();
                }
            }

        }

    }

    default VertexConsumer vertex(Matrix4f matrix4f, float f, float g, float h) {
        Vector4f vector4f = new Vector4f(f, g, h, 1.0F);
        vector4f.transform(matrix4f);
        return this.vertex((double)vector4f.x(), (double)vector4f.y(), (double)vector4f.z());
    }

    default VertexConsumer normal(Matrix3f matrix3f, float f, float g, float h) {
        Vector3f vector3f = new Vector3f(f, g, h);
        vector3f.transform(matrix3f);
        return this.normal(vector3f.x(), vector3f.y(), vector3f.z());
    }
}

