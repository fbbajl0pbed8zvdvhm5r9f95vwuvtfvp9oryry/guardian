package com.mojang.blaze3d.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EntityOutlineGenerator extends DefaultedVertexConsumer {
    private final VertexConsumer delegate;

    public EntityOutlineGenerator(VertexConsumer vertexConsumer) {
        this.delegate = vertexConsumer;
    }

    public void setColor(int i, int j, int k, int l) {
        super.defaultColor(i, j, k, l);
    }

    public void defaultColor(int i, int j, int k, int l) {
    }

    public void defaultOverlayCoords(int i, int j) {
    }

    public void unsetDefaultOverlayCoords() {
    }

    public VertexConsumer vertex(double d, double e, double f) {
        this.delegate.vertex(d, e, f).color(this.defaultR, this.defaultG, this.defaultB, this.defaultA).endVertex();
        return this;
    }

    public VertexConsumer color(int i, int j, int k, int l) {
        return this;
    }

    public VertexConsumer uv(float f, float g) {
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

    public void endVertex() {
    }
}

