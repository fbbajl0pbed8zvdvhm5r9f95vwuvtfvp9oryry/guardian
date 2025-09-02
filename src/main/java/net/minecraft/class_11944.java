package net.minecraft;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class class_11944 implements class_11942 {
    private static final int field_62649 = 1024;
    private static final int field_62650 = 12;
    private static final int field_62651 = 2;
    private final EnumMap<BillboardParticle.class_11941, class_11944.class_11946> field_62652 = new EnumMap<>(BillboardParticle.class_11941.class);

    public class_11944() {
        for (BillboardParticle.class_11941 enum_ : BillboardParticle.class_11941.values()) {
            this.field_62652.put(enum_, new class_11944.class_11946());
        }
    }

    public void method_74323(
        BillboardParticle.class_11941 enum_,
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
        this.field_62652.get(enum_).method_74327(f, g, h, i, j, k, l, m, n, o, p, q, r, s);
    }

    @Override
    public void method_74316() {
        this.field_62652.values().forEach(class_11944.class_11946::method_74326);
    }

    private void method_74324(VertexConsumerProvider.Immediate immediate) {
        for (Entry<BillboardParticle.class_11941, class_11944.class_11946> entry : this.field_62652.entrySet()) {
            VertexConsumer vertexConsumer = immediate.getBuffer(entry.getKey().method_74309());
            entry.getValue()
                .method_74328((f, g, h, i, j, k, l, m, n, o, p, q, r, s) -> this.method_74321(vertexConsumer, f, g, h, i, j, k, l, m, n, o, p, q, r, s));
        }

        immediate.draw();
    }

    protected void method_74321(
        VertexConsumer vertexConsumer, float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, int r, int s
    ) {
        Quaternionf quaternionf = new Quaternionf(i, j, k, l);
        this.method_74322(vertexConsumer, quaternionf, f, g, h, 1.0F, -1.0F, m, o, q, r, s);
        this.method_74322(vertexConsumer, quaternionf, f, g, h, 1.0F, 1.0F, m, o, p, r, s);
        this.method_74322(vertexConsumer, quaternionf, f, g, h, -1.0F, 1.0F, m, n, p, r, s);
        this.method_74322(vertexConsumer, quaternionf, f, g, h, -1.0F, -1.0F, m, n, q, r, s);
    }

    private void method_74322(
        VertexConsumer vertexConsumer, Quaternionf quaternionf, float f, float g, float h, float i, float j, float k, float l, float m, int n, int o
    ) {
        Vector3f vector3f = new Vector3f(i, j, 0.0F).rotate(quaternionf).mul(k).add(f, g, h);
        vertexConsumer.vertex(vector3f.x(), vector3f.y(), vector3f.z()).texture(l, m).color(n).light(o);
    }

    @Override
    public void submit(OrderedRenderCommandQueue orderedRenderCommandQueue) {
        orderedRenderCommandQueue.method_74315(this::method_74324);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface class_11945 {
        void consume(float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, int r, int s);
    }

    @Environment(EnvType.CLIENT)
    static class class_11946 {
        private int field_62653 = 1024;
        private float[] field_62654 = new float[12288];
        private int[] field_62655 = new int[2048];
        private int field_62656;

        public void method_74327(float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p, float q, int r, int s) {
            if (this.field_62656 >= this.field_62653) {
                this.method_74329();
            }

            int t = this.field_62656 * 12;
            this.field_62654[t++] = f;
            this.field_62654[t++] = g;
            this.field_62654[t++] = h;
            this.field_62654[t++] = i;
            this.field_62654[t++] = j;
            this.field_62654[t++] = k;
            this.field_62654[t++] = l;
            this.field_62654[t++] = m;
            this.field_62654[t++] = n;
            this.field_62654[t++] = o;
            this.field_62654[t++] = p;
            this.field_62654[t] = q;
            t = this.field_62656 * 2;
            this.field_62655[t++] = r;
            this.field_62655[t] = s;
            this.field_62656++;
        }

        public void method_74328(class_11944.class_11945 lvt1) {
            for (int i = 0; i < this.field_62656; i++) {
                int j = i * 12;
                int k = i * 2;
                lvt1.consume(
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j++],
                    this.field_62654[j],
                    this.field_62655[k++],
                    this.field_62655[k]
                );
            }
        }

        public void method_74326() {
            this.field_62656 = 0;
        }

        private void method_74329() {
            this.field_62653 *= 2;
            this.field_62654 = Arrays.copyOf(this.field_62654, this.field_62653 * 12);
            this.field_62655 = Arrays.copyOf(this.field_62655, this.field_62653 * 2);
        }
    }
}

