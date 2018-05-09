package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormatElement;

@Environment(EnvType.CLIENT)
public class RealmsVertexFormatElement {
    private final VertexFormatElement inner;

    public RealmsVertexFormatElement(VertexFormatElement vertexFormatElement) {
        this.inner = vertexFormatElement;
    }

    public VertexFormatElement getInner() {
        return this.inner;
    }

    @Override
    public int hashCode() {
        return this.inner.hashCode();
    }

    @Override
    public boolean equals(Object object) {
        return this.inner.equals(object);
    }

    @Override
    public String toString() {
        return this.inner.toString();
    }
}

