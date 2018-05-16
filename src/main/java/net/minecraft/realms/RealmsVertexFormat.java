package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormat;
import net.minecraft.client.render.vertex.VertexFormatElement;

@Environment(EnvType.CLIENT)
public class RealmsVertexFormat {
    private VertexFormat f_7307692;

    public RealmsVertexFormat(VertexFormat vertexFormat) {
        this.f_7307692 = vertexFormat;
    }

    public RealmsVertexFormat from(VertexFormat vertexFormat) {
        this.f_7307692 = vertexFormat;
        return this;
    }

    public VertexFormat getVertexFormat() {
        return this.f_7307692;
    }

    public void clear() {
        this.f_7307692.clear();
    }

    public int getUvOffset(int i) {
        return this.f_7307692.getUvOffset(i);
    }

    public int getElementCount() {
        return this.f_7307692.getElementCount();
    }

    public boolean hasColor() {
        return this.f_7307692.hasColor();
    }

    public boolean hasUv(int i) {
        return this.f_7307692.hasUv(i);
    }

    public RealmsVertexFormatElement getElement(int i) {
        return new RealmsVertexFormatElement(this.f_7307692.getElement(i));
    }

    public RealmsVertexFormat addElement(RealmsVertexFormatElement realmsVertexFormatElement) {
        return this.from(this.f_7307692.addElement(realmsVertexFormatElement.getVertexFormatElement()));
    }

    public int getColorOffset() {
        return this.f_7307692.getColorOffset();
    }

    public List<RealmsVertexFormatElement> getElements() {
        List<RealmsVertexFormatElement> list = Lists.newArrayList();

        for (VertexFormatElement vertexFormatElement : this.f_7307692.getElements()) {
            list.add(new RealmsVertexFormatElement(vertexFormatElement));
        }

        return list;
    }

    public boolean hasNormal() {
        return this.f_7307692.hasNormal();
    }

    public int getVertexSize() {
        return this.f_7307692.getVertexSize();
    }

    public int getOffset(int i) {
        return this.f_7307692.getOffset(i);
    }

    public int getNormalOffset() {
        return this.f_7307692.getNormalOffset();
    }

    public int getIntegerSize() {
        return this.f_7307692.getIntSize();
    }

    @Override
    public boolean equals(Object object) {
        return this.f_7307692.equals(object);
    }

    @Override
    public int hashCode() {
        return this.f_7307692.hashCode();
    }

    @Override
    public String toString() {
        return this.f_7307692.toString();
    }
}

