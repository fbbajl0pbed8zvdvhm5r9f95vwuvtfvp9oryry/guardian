package net.minecraft.client.particle;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Submittable;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BillboardParticleSubmittable implements Submittable {
    private static final int INITIAL_BUFFER_MAX_LENGTH = 1024;
    private static final int BUFFER_FLOAT_FIELDS = 12;
    private static final int BUFFER_INT_FIELDS = 2;
    private final EnumMap<BillboardParticle.RenderType, BillboardParticleSubmittable.Buffer> bufferByType = new EnumMap<>(BillboardParticle.RenderType.class);

    public BillboardParticleSubmittable() {
        for (BillboardParticle.RenderType renderType : BillboardParticle.RenderType.values()) {
            this.bufferByType.put(renderType, new BillboardParticleSubmittable.Buffer());
        }
    }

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
        this.bufferByType.get(renderType).vertex(x, y, z, rotationX, rotationY, rotationZ, rotationW, size, minU, maxU, minV, maxV, color, brightness);
    }

    @Override
    public void onFrameEnd() {
        this.bufferByType.values().forEach(BillboardParticleSubmittable.Buffer::reset);
    }

    private void draw(VertexConsumerProvider.Immediate vertexConsumers) {
        for (Entry<BillboardParticle.RenderType, BillboardParticleSubmittable.Buffer> entry : this.bufferByType.entrySet()) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entry.getKey().getRenderLayer());
            entry.getValue()
                .render(
                    (x, y, z, rotationX, rotationY, rotationZ, rotationW, size, minU, maxU, minV, maxV, color, brightness) -> this.drawFace(
                        vertexConsumer, x, y, z, rotationX, rotationY, rotationZ, rotationW, size, minU, maxU, minV, maxV, color, brightness
                    )
                );
        }

        vertexConsumers.draw();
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
        queue.submitCustom(this::draw);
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
}

