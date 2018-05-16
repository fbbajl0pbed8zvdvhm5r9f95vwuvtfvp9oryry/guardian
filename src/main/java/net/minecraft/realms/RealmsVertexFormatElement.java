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

    public boolean m_50929086() {
        return this.inner.isPosition();
    }

    public int m_10359579() {
        return this.inner.getIndex();
    }

    public int m_76025689() {
        return this.inner.getByteSize();
    }

    public int m_44256208() {
        return this.inner.getCount();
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

