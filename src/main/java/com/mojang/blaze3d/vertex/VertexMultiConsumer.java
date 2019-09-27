package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexMultiConsumer implements VertexConsumer {
    private final Iterable<VertexConsumer> delegates;

    public VertexMultiConsumer(ImmutableList<VertexConsumer> immutableList) {
        for(int i = 0; i < immutableList.size(); ++i) {
            for(int j = i + 1; j < immutableList.size(); ++j) {
                if (immutableList.get(i) == immutableList.get(j)) {
                    throw new IllegalArgumentException("Duplicate delegates");
                }
            }
        }

        this.delegates = immutableList;
    }

    public VertexConsumer vertex(double d, double e, double f) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.vertex(d, e, f);
        });
        return this;
    }

    public VertexConsumer color(int i, int j, int k, int l) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.color(i, j, k, l);
        });
        return this;
    }

    public VertexConsumer uv(float f, float g) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.uv(f, g);
        });
        return this;
    }

    public VertexConsumer overlayCoords(int i, int j) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.uv2(i, j);
        });
        return this;
    }

    public VertexConsumer uv2(int i, int j) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.uv2(i, j);
        });
        return this;
    }

    public VertexConsumer normal(float f, float g, float h) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.normal(f, g, h);
        });
        return this;
    }

    public void endVertex() {
        this.delegates.forEach(VertexConsumer::endVertex);
    }

    public void defaultOverlayCoords(int i, int j) {
        this.delegates.forEach((vertexConsumer) -> {
            vertexConsumer.defaultOverlayCoords(i, j);
        });
    }

    public void unsetDefaultOverlayCoords() {
        this.delegates.forEach(VertexConsumer::unsetDefaultOverlayCoords);
    }
}

