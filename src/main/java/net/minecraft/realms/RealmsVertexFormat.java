package net.minecraft.realms;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsVertexFormat {
    private VertexFormat v;

    public RealmsVertexFormat(VertexFormat vertexFormat) {
        this.v = vertexFormat;
    }

    public RealmsVertexFormat from(VertexFormat vertexFormat) {
        this.v = vertexFormat;
        return this;
    }

    public VertexFormat getVertexFormat() {
        return this.v;
    }

    public void clear() {
        this.v.clear();
    }

    public RealmsVertexFormat addElement(RealmsVertexFormatElement realmsVertexFormatElement) {
        return this.from(this.v.addElement(realmsVertexFormatElement.getVertexFormatElement()));
    }

    public List<RealmsVertexFormatElement> getElements() {
        List<RealmsVertexFormatElement> list = Lists.newArrayList();
        Iterator var2 = this.v.getElements().iterator();

        while(var2.hasNext()) {
            VertexFormatElement vertexFormatElement = (VertexFormatElement)var2.next();
            list.add(new RealmsVertexFormatElement(vertexFormatElement));
        }

        return list;
    }

    public boolean equals(Object object) {
        return this.v.equals(object);
    }

    public int hashCode() {
        return this.v.hashCode();
    }

    public String toString() {
        return this.v.toString();
    }
}

