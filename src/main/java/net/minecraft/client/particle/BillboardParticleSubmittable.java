package net.minecraft.client.particle;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11977$class_12051;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Submittable;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class BillboardParticleSubmittable implements Submittable, OrderedRenderCommandQueue.LayeredCustom {
    private static final int INITIAL_BUFFER_MAX_LENGTH = 1024;
    private static final int BUFFER_FLOAT_FIELDS = 12;
    private static final int BUFFER_INT_FIELDS = 2;
    private final Map<BillboardParticle.RenderType, BillboardParticleSubmittable.Buffer> bufferByType = new HashMap<>();
    private int field_62946;

    public void render(
        BillboardParticle.RenderType renderType,
        float x,
        float y,
        float z,
        float rotationX,
        float rotationY,
        float rotationZ,
        float rotationW,
        float size,
        float minU,
        float maxU,
        float minV,
        float maxV,
        int color,
        int brightness
    ) {
        this.bufferByType
            .computeIfAbsent(renderType, renderTypex -> new BillboardParticleSubmittable.Buffer())
            .vertex(x, y, z, rotationX, rotationY, rotationZ, rotationW, size, minU, maxU, minV, maxV, color, brightness);
        this.field_62946++;
    }

    @Override
    public void onFrameEnd() {
        this.bufferByType.values().forEach(BillboardParticleSubmittable.Buffer::reset);
        this.field_62946 = 0;
    }

    @Nullable
    @Override
    public BillboardParticleSubmittable.class_12041 method_74755(class_11977$class_12051 autoCloseable) {
        int i = this.field_62946 * 4;

        try (BufferAllocator bufferAllocator = BufferAllocator.fixedSized(i * VertexFormats.POSITION_TEXTURE_COLOR_LIGHT.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
            Map<BillboardParticle.RenderType, BillboardParticleSubmittable.class_12042> map = new HashMap<>();
            int j = 0;

            for (Entry<BillboardParticle.RenderType, BillboardParticleSubmittable.Buffer> entry : this.bufferByType.entrySet()) {
                entry.getValue()
                    .render((f, g, h, ix, jx, k, l, m, n, o, p, q, r, s) -> this.drawFace(bufferBuilder, f, g, h, ix, jx, k, l, m, n, o, p, q, r, s));
                if (entry.getValue().method_74756() > 0) {
                    map.put(entry.getKey(), new BillboardParticleSubmittable.class_12042(j, entry.getValue().method_74756() * 6));
                }

                j += entry.getValue().method_74756() * 4;
            }

            BuiltBuffer builtBuffer = bufferBuilder.endNullable();
            if (builtBuffer != null) {
                autoCloseable.method_74835(builtBuffer.getBuffer());
                RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS).getIndexBuffer(builtBuffer.getDrawParameters().indexCount());
                GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                    .write(
                        RenderSystem.getModelViewMatrix(),
                        new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                        new Vector3f(),
                        RenderSystem.getTextureMatrix(),
                        RenderSystem.getShaderLineWidth()
                    );
                return new BillboardParticleSubmittable.class_12041(builtBuffer.getDrawParameters().indexCount(), gpuBufferSlice, map);
            } else {
                return null;
            }
        }
    }

    @Override
    public void draw(
        BillboardParticleSubmittable.class_12041 record,
        class_11977$class_12051 autoCloseable,
        RenderPass renderPass,
        TextureManager textureManager,
        boolean bl
    ) {
        RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
        renderPass.setVertexBuffer(0, autoCloseable.method_74834());
        renderPass.setIndexBuffer(shapeIndexBuffer.getIndexBuffer(record.indexCount), shapeIndexBuffer.getIndexType());
        renderPass.setUniform("DynamicTransforms", record.dynamicTransforms);

        for (Entry<BillboardParticle.RenderType, BillboardParticleSubmittable.class_12042> entry : record.layers.entrySet()) {
            if (bl == entry.getKey().translucent()) {
                renderPass.setPipeline(entry.getKey().pipeline());
                renderPass.bindSampler("Sampler0", textureManager.getTexture(entry.getKey().textureAtlasLocation()).getGlTextureView());
                renderPass.drawIndexed(entry.getValue().vertexOffset, 0, entry.getValue().indexCount, 1);
            }
        }
    }

    protected void drawFace(
        VertexConsumer vertexConsumer,
        float x,
        float y,
        float z,
        float rotationX,
        float rotationY,
        float rotationZ,
        float rotationW,
        float size,
        float minU,
        float maxU,
        float minV,
        float maxV,
        int color,
        int brightness
    ) {
        Quaternionf quaternionf = new Quaternionf(rotationX, rotationY, rotationZ, rotationW);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, 1.0F, -1.0F, size, maxU, maxV, color, brightness);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, 1.0F, 1.0F, size, maxU, minV, color, brightness);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, -1.0F, 1.0F, size, minU, minV, color, brightness);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, -1.0F, -1.0F, size, minU, maxV, color, brightness);
    }

    private void renderVertex(
        VertexConsumer vertexConsumer,
        Quaternionf rotation,
        float x,
        float y,
        float z,
        float localX,
        float localY,
        float size,
        float maxU,
        float maxV,
        int color,
        int brightness
    ) {
        Vector3f vector3f = new Vector3f(localX, localY, 0.0F).rotate(rotation).mul(size).add(x, y, z);
        vertexConsumer.vertex(vector3f.x(), vector3f.y(), vector3f.z()).texture(maxU, maxV).color(color).light(brightness);
    }

    @Override
    public void submit(OrderedRenderCommandQueue queue) {
        if (this.field_62946 > 0) {
            queue.submitCustom(this);
        }
    }

    @Environment(EnvType.CLIENT)
    static class Buffer {
        private int maxVertices = 1024;
        private float[] floatData = new float[12288];
        private int[] intData = new int[2048];
        private int nextVertexIndex;

        public void vertex(
            float x,
            float y,
            float z,
            float rotationX,
            float rotationY,
            float rotationZ,
            float rotationW,
            float size,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int color,
            int brightness
        ) {
            if (this.nextVertexIndex >= this.maxVertices) {
                this.increaseCapacity();
            }

            int i = this.nextVertexIndex * 12;
            this.floatData[i++] = x;
            this.floatData[i++] = y;
            this.floatData[i++] = z;
            this.floatData[i++] = rotationX;
            this.floatData[i++] = rotationY;
            this.floatData[i++] = rotationZ;
            this.floatData[i++] = rotationW;
            this.floatData[i++] = size;
            this.floatData[i++] = minU;
            this.floatData[i++] = maxU;
            this.floatData[i++] = minV;
            this.floatData[i] = maxV;
            i = this.nextVertexIndex * 2;
            this.intData[i++] = color;
            this.intData[i] = brightness;
            this.nextVertexIndex++;
        }

        public void render(BillboardParticleSubmittable.Consumer vertexConsumer) {
            for (int i = 0; i < this.nextVertexIndex; i++) {
                int j = i * 12;
                int k = i * 2;
                vertexConsumer.consume(
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j++],
                    this.floatData[j],
                    this.intData[k++],
                    this.intData[k]
                );
            }
        }

        public void reset() {
            this.nextVertexIndex = 0;
        }

        private void increaseCapacity() {
            this.maxVertices *= 2;
            this.floatData = Arrays.copyOf(this.floatData, this.maxVertices * 12);
            this.intData = Arrays.copyOf(this.intData, this.maxVertices * 2);
        }

        public int method_74756() {
            return this.nextVertexIndex;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Consumer {
        void consume(
            float x,
            float y,
            float z,
            float rotationX,
            float rotationY,
            float rotationZ,
            float rotationW,
            float size,
            float minU,
            float maxU,
            float minV,
            float maxV,
            int color,
            int brightness
        );
    }

    @Environment(EnvType.CLIENT)
    public record class_12041(
        int indexCount, GpuBufferSlice dynamicTransforms, Map<BillboardParticle.RenderType, BillboardParticleSubmittable.class_12042> layers
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record class_12042(int vertexOffset, int indexCount) {
    }
}

