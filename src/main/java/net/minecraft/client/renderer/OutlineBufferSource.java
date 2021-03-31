package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultedVertexConsumer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OutlineBufferSource implements MultiBufferSource {
    private final MultiBufferSource.BufferSource bufferSource;
    private final MultiBufferSource.BufferSource outlineBufferSource = MultiBufferSource.immediate(new BufferBuilder(256));
    private int teamR = 255;
    private int teamG = 255;
    private int teamB = 255;
    private int teamA = 255;

    public OutlineBufferSource(MultiBufferSource.BufferSource bufferSource) {
        this.bufferSource = bufferSource;
    }

    public VertexConsumer getBuffer(RenderType renderType) {
        VertexConsumer vertexConsumer2;
        if (renderType.isOutline()) {
            vertexConsumer2 = this.outlineBufferSource.getBuffer(renderType);
            return new EntityOutlineGenerator(vertexConsumer2, this.teamR, this.teamG, this.teamB, this.teamA);
        } else {
            vertexConsumer2 = this.bufferSource.getBuffer(renderType);
            Optional<RenderType> optional = renderType.outline();
            if (optional.isPresent()) {
                VertexConsumer vertexConsumer3 = this.outlineBufferSource.getBuffer((RenderType)optional.get());
                EntityOutlineGenerator entityOutlineGenerator = new EntityOutlineGenerator(vertexConsumer3, this.teamR, this.teamG, this.teamB, this.teamA);
                return VertexMultiConsumer.create(entityOutlineGenerator, vertexConsumer2);
            } else {
                return vertexConsumer2;
            }
        }
    }

    public void setColor(int i, int j, int k, int l) {
        this.teamR = i;
        this.teamG = j;
        this.teamB = k;
        this.teamA = l;
    }

    public void endOutlineBatch() {
        this.outlineBufferSource.endBatch();
    }

    @Environment(EnvType.CLIENT)
    static class EntityOutlineGenerator extends DefaultedVertexConsumer {
        private final VertexConsumer delegate;
        private double x;
        private double y;
        private double z;
        private float u;
        private float v;

        private EntityOutlineGenerator(VertexConsumer vertexConsumer, int i, int j, int k, int l) {
            this.delegate = vertexConsumer;
            super.defaultColor(i, j, k, l);
        }

        public void defaultColor(int i, int j, int k, int l) {
        }

        public void unsetDefaultColor() {
        }

        public VertexConsumer vertex(double d, double e, double f) {
            this.x = d;
            this.y = e;
            this.z = f;
            return this;
        }

        public VertexConsumer color(int i, int j, int k, int l) {
            return this;
        }

        public VertexConsumer uv(float f, float g) {
            this.u = f;
            this.v = g;
            return this;
        }

        public VertexConsumer overlayCoords(int i, int j) {
            return this;
        }

        public VertexConsumer uv2(int i, int j) {
            return this;
        }

        public VertexConsumer normal(float f, float g, float h) {
            return this;
        }

        public void vertex(float f, float g, float h, float i, float j, float k, float l, float m, float n, int o, int p, float q, float r, float s) {
            this.delegate.vertex((double)f, (double)g, (double)h).color(this.defaultR, this.defaultG, this.defaultB, this.defaultA).uv(m, n).endVertex();
        }

        public void endVertex() {
            this.delegate.vertex(this.x, this.y, this.z).color(this.defaultR, this.defaultG, this.defaultB, this.defaultA).uv(this.u, this.v).endVertex();
        }
    }
}

