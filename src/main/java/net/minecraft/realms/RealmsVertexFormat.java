package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormat;

@Environment(EnvType.CLIENT)
public class RealmsVertexFormat {
    private VertexFormat f_75750165;

    public RealmsVertexFormat(VertexFormat vertexFormat) {
        this.f_75750165 = vertexFormat;
    }

    public RealmsVertexFormat m_79965290(VertexFormat vertexFormat) {
        this.f_75750165 = vertexFormat;
        return this;
    }

    public RealmsVertexFormat m_05115759(RealmsVertexFormatElement realmsVertexFormatElement) {
        return this.m_79965290(this.f_75750165.addElement(realmsVertexFormatElement.getInner()));
    }

    @Override
    public boolean equals(Object object) {
        return this.f_75750165.equals(object);
    }

    @Override
    public int hashCode() {
        return this.f_75750165.hashCode();
    }

    @Override
    public String toString() {
        return this.f_75750165.toString();
    }
}

