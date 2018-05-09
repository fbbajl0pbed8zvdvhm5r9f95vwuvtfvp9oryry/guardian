package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormat;

@Environment(EnvType.CLIENT)
public class RealmsVertexFormat {
    private VertexFormat f_7307692;

    public RealmsVertexFormat(VertexFormat vertexFormat) {
        this.f_7307692 = vertexFormat;
    }

    public RealmsVertexFormat m_7328554(VertexFormat vertexFormat) {
        this.f_7307692 = vertexFormat;
        return this;
    }

    public RealmsVertexFormat m_8965696(RealmsVertexFormatElement realmsVertexFormatElement) {
        return this.m_7328554(this.f_7307692.addElement(realmsVertexFormatElement.getInner()));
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

