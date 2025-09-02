package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.SingleQuadParticle;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class QuadParticleRenderState implements ParticleGroupRenderState {
    private static final int INITIAL_PARTICLE_CAPACITY = 1024;
    private static final int FLOATS_PER_PARTICLE = 12;
    private static final int INTS_PER_PARTICLE = 2;
    private final EnumMap<SingleQuadParticle.Layer, QuadParticleRenderState.Storage> particles = new EnumMap<>(SingleQuadParticle.Layer.class);

    public QuadParticleRenderState() {
        for (SingleQuadParticle.Layer layer : SingleQuadParticle.Layer.values()) {
            this.particles.put(layer, new QuadParticleRenderState.Storage());
        }
    }

    public void add(
        SingleQuadParticle.Layer layer,
        float f,
        float g,
        float h,
        float i,
        float j,
        float k,
        float l,
        float m,
        float n,
        float o,
        float p,
        float q,
        int r,
        int s
    ) {
        this.particles.get(layer).add(f, g, h, i, j, k, l, m, n, o, p, q, r, s);
    }

    @Override
    public void clear() {
        this.particles.values().forEach(QuadParticleRenderState.Storage::clear);
    }

    private void render(MultiBufferSource.BufferSource bufferSource) {
        for (Entry<SingleQuadParticle.Layer, QuadParticleRenderState.Storage> entry : this.particles.entrySet()) {
            VertexConsumer vertexConsumer = bufferSource.getBuffer(entry.getKey().getRenderType());
            entry.getValue()
                .forEachParticle((f, g, h, i, j, k, l, m, n, o, p, q, r, s) -> this.renderRotatedQuad(vertexConsumer, f, g, h, i, j, k, l, m, n, o, p, q, r, s));
        }

        bufferSource.endBatch();
    }

    protected void renderRotatedQuad(
        VertexConsumer vertexConsumer, float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, int r, int s
    ) {
        Quaternionf quaternionf = new Quaternionf(i, j, k, l);
        this.renderVertex(vertexConsumer, quaternionf, f, g, h, 1.0F, -1.0F, m, o, q, r, s);
        this.renderVertex(vertexConsumer, quaternionf, f, g, h, 1.0F, 1.0F, m, o, p, r, s);
        this.renderVertex(vertexConsumer, quaternionf, f, g, h, -1.0F, 1.0F, m, n, p, r, s);
        this.renderVertex(vertexConsumer, quaternionf, f, g, h, -1.0F, -1.0F, m, n, q, r, s);
    }

    private void renderVertex(
        VertexConsumer vertexConsumer, Quaternionf quaternionf, float f, float g, float h, float i, float j, float k, float l, float m, int n, int o
    ) {
        Vector3f vector3f = new Vector3f(i, j, 0.0F).rotate(quaternionf).mul(k).add(f, g, h);
        vertexConsumer.addVertex(vector3f.x(), vector3f.y(), vector3f.z()).setUv(l, m).setColor(n).setLight(o);
    }

    @Override
    public void submit(SubmitNodeCollector submitNodeCollector) {
        submitNodeCollector.submitParticleGroup(this::render);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface ParticleConsumer {
        void consume(float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, int r, int s);
    }

    @Environment(EnvType.CLIENT)
    static class Storage {
        private int capacity = 1024;
        private float[] floatValues = new float[12288];
        private int[] intValues = new int[2048];
        private int currentParticleIndex;

        public void add(float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, int r, int s) {
            if (this.currentParticleIndex >= this.capacity) {
                this.grow();
            }

            int t = this.currentParticleIndex * 12;
            this.floatValues[t++] = f;
            this.floatValues[t++] = g;
            this.floatValues[t++] = h;
            this.floatValues[t++] = i;
            this.floatValues[t++] = j;
            this.floatValues[t++] = k;
            this.floatValues[t++] = l;
            this.floatValues[t++] = m;
            this.floatValues[t++] = n;
            this.floatValues[t++] = o;
            this.floatValues[t++] = p;
            this.floatValues[t] = q;
            t = this.currentParticleIndex * 2;
            this.intValues[t++] = r;
            this.intValues[t] = s;
            this.currentParticleIndex++;
        }

        public void forEachParticle(QuadParticleRenderState.ParticleConsumer particleConsumer) {
            for (int i = 0; i < this.currentParticleIndex; i++) {
                int j = i * 12;
                int k = i * 2;
                particleConsumer.consume(
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j++],
                    this.floatValues[j],
                    this.intValues[k++],
                    this.intValues[k]
                );
            }
        }

        public void clear() {
            this.currentParticleIndex = 0;
        }

        private void grow() {
            this.capacity *= 2;
            this.floatValues = Arrays.copyOf(this.floatValues, this.capacity * 12);
            this.intValues = Arrays.copyOf(this.intValues, this.capacity * 2);
        }
    }
}

