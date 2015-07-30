package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormat;
import net.minecraft.client.render.vertex.VertexFormatElement;

@Environment(EnvType.CLIENT)
public class RealmsVertexFormat {
    private VertexFormat inner;

    public RealmsVertexFormat(VertexFormat vertexFormat) {
        this.inner = vertexFormat;
    }

    public RealmsVertexFormat from(VertexFormat vertexFormat) {
        this.inner = vertexFormat;
        return this;
    }

    public VertexFormat getVertexFormat() {
        return this.inner;
    }

    public void clear() {
        this.inner.clear();
    }

    public int getUvOffset(int i) {
        return this.inner.getUvOffset(i);
    }

    public int getElementCount() {
        return this.inner.getElementCount();
    }

    public boolean hasColor() {
        return this.inner.hasColor();
    }

    public boolean hasUv(int i) {
        return this.inner.hasUv(i);
    }

    public RealmsVertexFormatElement getElement(int i) {
        return new RealmsVertexFormatElement(this.inner.getElement(i));
    }

    public RealmsVertexFormat addElement(RealmsVertexFormatElement realmsVertexFormatElement) {
        return this.from(this.inner.addElement(realmsVertexFormatElement.getVertexFormatElement()));
    }

    public int getColorOffset() {
        return this.inner.getColorOffset();
    }

    public List<RealmsVertexFormatElement> getElements() {
        List<RealmsVertexFormatElement> list = Lists.newArrayList();

        for (VertexFormatElement vertexFormatElement : this.inner.getElements()) {
            list.add(new RealmsVertexFormatElement(vertexFormatElement));
        }

        return list;
    }

    public boolean hasNormal() {
        return this.inner.hasNormal();
    }

    public int getVertexSize() {
        return this.inner.getVertexSize();
    }

    public int getOffset(int i) {
        return this.inner.getOffset(i);
    }

    public int getNormalOffset() {
        return this.inner.getNormalOffset();
    }

    public int getIntegerSize() {
        return this.inner.getIntSize();
    }

    @Override
    public boolean equals(Object object) {
        return this.inner.equals(object);
    }

    @Override
    public int hashCode() {
        return this.inner.hashCode();
    }

    @Override
    public String toString() {
        return this.inner.toString();
    }
}

