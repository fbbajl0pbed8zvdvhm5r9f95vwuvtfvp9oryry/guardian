package com.mojang.blaze3d.vertex;

import com.mojang.math.Matrix4f;
import com.mojang.math.Vector4f;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Vec3i;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public interface VertexConsumer {
    VertexConsumer vertex(double var1, double var3, double var5);

    VertexConsumer color(int var1, int var2, int var3, int var4);

    VertexConsumer uv(float var1, float var2);

    VertexConsumer overlayCoords(int var1, int var2);

    VertexConsumer uv2(int var1, int var2);

    VertexConsumer normal(float var1, float var2, float var3);

    void endVertex();

    void defaultOverlayCoords(int var1, int var2);

    void unsetDefaultOverlayCoords();

    default VertexConsumer color(float f, float g, float h, float i) {
        return this.color((int)(f * 255.0F), (int)(g * 255.0F), (int)(h * 255.0F), (int)(i * 255.0F));
    }

    default VertexConsumer uv2(int i) {
        return this.uv2(i & '\uffff', i >> 16 & '\uffff');
    }

    default void putBulkData(Matrix4f matrix4f, BakedQuad bakedQuad, float f, float g, float h, int i) {
        this.putBulkData(matrix4f, bakedQuad, new float[]{1.0F, 1.0F, 1.0F, 1.0F}, f, g, h, new int[]{i, i, i, i}, false);
    }

    default void putBulkData(Matrix4f matrix4f, BakedQuad bakedQuad, float[] fs, float f, float g, float h, int[] is, boolean bl) {
        int[] js = bakedQuad.getVertices();
        Vec3i vec3i = bakedQuad.getDirection().getNormal();
        int i = true;
        int j = js.length / 8;
        MemoryStack memoryStack = MemoryStack.stackPush();
        Throwable var14 = null;

        try {
            ByteBuffer byteBuffer = memoryStack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
            IntBuffer intBuffer = byteBuffer.asIntBuffer();

            for(int k = 0; k < j; ++k) {
                intBuffer.clear();
                intBuffer.put(js, k * 8, 8);
                float l = byteBuffer.getFloat(0);
                float m = byteBuffer.getFloat(4);
                float n = byteBuffer.getFloat(8);
                byte e;
                byte r;
                byte s;
                int t;
                if (bl) {
                    t = byteBuffer.get(12) & 255;
                    int p = byteBuffer.get(13) & 255;
                    int q = byteBuffer.get(14) & 255;
                    e = (byte)((int)((float)t * fs[k] * f));
                    r = (byte)((int)((float)p * fs[k] * g));
                    s = (byte)((int)((float)q * fs[k] * h));
                } else {
                    e = (byte)((int)(255.0F * fs[k] * f));
                    r = (byte)((int)(255.0F * fs[k] * g));
                    s = (byte)((int)(255.0F * fs[k] * h));
                }

                t = is[k];
                float u = byteBuffer.getFloat(16);
                float v = byteBuffer.getFloat(20);
                this.vertex(matrix4f, l, m, n);
                this.color(e, r, s, 255);
                this.uv(u, v);
                this.uv2(t);
                this.normal((float)vec3i.getX(), (float)vec3i.getY(), (float)vec3i.getZ());
                this.endVertex();
            }
        } catch (Throwable var34) {
            var14 = var34;
            throw var34;
        } finally {
            if (memoryStack != null) {
                if (var14 != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable var33) {
                        var14.addSuppressed(var33);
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
}

