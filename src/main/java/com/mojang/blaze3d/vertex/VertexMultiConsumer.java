package com.mojang.blaze3d.vertex;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexMultiConsumer {
    public static VertexConsumer create() {
        throw new IllegalArgumentException();
    }

    public static VertexConsumer create(VertexConsumer consumer) {
        return consumer;
    }

    public static VertexConsumer create(VertexConsumer first, VertexConsumer second) {
        return new VertexMultiConsumer.Double(first, second);
    }

    public static VertexConsumer create(VertexConsumer... delegates) {
        return new VertexMultiConsumer.Multiple(delegates);
    }

    @Environment(EnvType.CLIENT)
    static class Double implements VertexConsumer {
        private final VertexConsumer first;
        private final VertexConsumer second;

        public Double(VertexConsumer first, VertexConsumer second) {
            if (first == second) {
                throw new IllegalArgumentException("Duplicate delegates");
            }

            this.first = first;
            this.second = second;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.first.vertex(x, y, z);
            this.second.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.first.color(red, green, blue, alpha);
            this.second.color(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            this.first.uv(u, v);
            this.second.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            this.first.overlayCoords(u, v);
            this.second.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            this.first.uv2(u, v);
            this.second.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.first.normal(x, y, z);
            this.second.normal(x, y, z);
            return this;
        }

        @Override
        public void vertex(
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
            this.first.vertex(x, y, z, red, green, blue, alpha, texU, texV, overlayUV, lightmapUV, normalX, normalY, normalZ);
            this.second.vertex(x, y, z, red, green, blue, alpha, texU, texV, overlayUV, lightmapUV, normalX, normalY, normalZ);
        }

        @Override
        public void endVertex() {
            this.first.endVertex();
            this.second.endVertex();
        }

        @Override
        public void defaultColor(int defaultR, int defaultG, int defaultB, int defaultA) {
            this.first.defaultColor(defaultR, defaultG, defaultB, defaultA);
            this.second.defaultColor(defaultR, defaultG, defaultB, defaultA);
        }

        @Override
        public void unsetDefaultColor() {
            this.first.unsetDefaultColor();
            this.second.unsetDefaultColor();
        }
    }

    @Environment(EnvType.CLIENT)
    static class Multiple implements VertexConsumer {
        private final VertexConsumer[] delegates;

        public Multiple(VertexConsumer[] delegates) {
            for (int i = 0; i < delegates.length; i++) {
                for (int j = i + 1; j < delegates.length; j++) {
                    if (delegates[i] == delegates[j]) {
                        throw new IllegalArgumentException("Duplicate delegates");
                    }
                }
            }

            this.delegates = delegates;
        }

        private void forEach(Consumer<VertexConsumer> consumer) {
            for (VertexConsumer vertexConsumer : this.delegates) {
                consumer.accept(vertexConsumer);
            }
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.forEach(consumer -> consumer.vertex(x, y, z));
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.forEach(consumer -> consumer.color(red, green, blue, alpha));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            this.forEach(consumer -> consumer.uv(u, v));
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            this.forEach(consumer -> consumer.overlayCoords(u, v));
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            this.forEach(consumer -> consumer.uv2(u, v));
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.forEach(consumer -> consumer.normal(x, y, z));
            return this;
        }

        @Override
        public void vertex(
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
            this.forEach(consumer -> consumer.vertex(x, y, z, red, green, blue, alpha, texU, texV, overlayUV, lightmapUV, normalX, normalY, normalZ));
        }

        @Override
        public void endVertex() {
            this.forEach(VertexConsumer::endVertex);
        }

        @Override
        public void defaultColor(int defaultR, int defaultG, int defaultB, int defaultA) {
            this.forEach(consumer -> consumer.defaultColor(defaultR, defaultG, defaultB, defaultA));
        }

        @Override
        public void unsetDefaultColor() {
            this.forEach(VertexConsumer::unsetDefaultColor);
        }
    }
}

