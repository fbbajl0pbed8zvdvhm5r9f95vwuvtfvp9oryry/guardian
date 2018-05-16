package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.VertexFormat;
import net.minecraft.client.render.vertex.VertexFormatElement;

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

    public VertexFormat m_09607970() {
        return this.f_75750165;
    }

    public void m_24696622() {
        this.f_75750165.clear();
    }

    public int m_21549879(int i) {
        return this.f_75750165.getUvOffset(i);
    }

    public int m_13387192() {
        return this.f_75750165.getElementCount();
    }

    public boolean m_36957795() {
        return this.f_75750165.hasColor();
    }

    public boolean m_08323942(int i) {
        return this.f_75750165.hasUv(i);
    }

    public RealmsVertexFormatElement m_79806412(int i) {
        return new RealmsVertexFormatElement(this.f_75750165.getElement(i));
    }

    public RealmsVertexFormat m_05115759(RealmsVertexFormatElement realmsVertexFormatElement) {
        return this.m_79965290(this.f_75750165.addElement(realmsVertexFormatElement.getInner()));
    }

    public int m_61086765() {
        return this.f_75750165.getColorOffset();
    }

    public List<RealmsVertexFormatElement> m_99488338() {
        List<RealmsVertexFormatElement> list = Lists.newArrayList();

        for (VertexFormatElement vertexFormatElement : this.f_75750165.getElements()) {
            list.add(new RealmsVertexFormatElement(vertexFormatElement));
        }

        return list;
    }

    public boolean m_25266747() {
        return this.f_75750165.hasNormal();
    }

    public int m_55259045() {
        return this.f_75750165.getVertexSize();
    }

    public int m_67050526(int i) {
        return this.f_75750165.getOffset(i);
    }

    public int m_55516830() {
        return this.f_75750165.getNormalOffset();
    }

    public int m_03839451() {
        return this.f_75750165.getIntSize();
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

