package net.minecraft.client.render.vertex;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VertexFormat {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List elements = new ArrayList();
    private final List offsets;
    private int size;

    public VertexFormat(VertexFormat var1) {
        this();

        for (int var2 = 0; var2 < var1.getElementCount(); var2++) {
            this.elements.add(var1.getElement(var2));
            this.offsets.add(var1.getUvOffset(var2));
        }

        this.size = var1.getVertexSize();
    }

    public VertexFormat() {
        this(new ArrayList(0));
    }

    @Override
    public int hashCode() {
        int var1 = 0;

        for (int var2 = 0; var2 < this.elements.size(); var2++) {
            int var3 = var2 * 12 % 20;
            int var4 = ((VertexFormatElement)this.elements.get(var2)).hashCode();
            var1 ^= var4 << var3;
        }

        return var1;
    }

    public VertexFormat(List var1) {
        int var2 = 0;
        this.offsets = new ArrayList(var1.size());

        for (int var3 = 0; var3 < var1.size(); var3++) {
            VertexFormatElement var4 = (VertexFormatElement)var1.get(var3);
            var4.setFormatSize(var2);
            this.offsets.add(var2);
            this.elements.add(var4);
            var2 += var4.getByteSize();
        }

        this.size = var2;
    }

    public void clear() {
        this.elements.clear();
        this.offsets.clear();
        this.size = 0;
    }

    public void add(VertexFormatElement var1) {
        if (var1.isPosition() && this.hasPositionElement()) {
            LOGGER.warn("VertexFormat error: Trying to add a position VertexElement when one already exists, ignoring.");
        } else {
            this.elements.add(var1);
            this.offsets.add(this.size);
            var1.setFormatSize(this.size);
            this.size = this.size + var1.getByteSize();
        }
    }

    @Override
    public String toString() {
        String var1 = "format: " + this.elements.size() + " elements: ";

        for (int var2 = 0; var2 < this.elements.size(); var2++) {
            var1 = var1 + ((VertexFormatElement)this.elements.get(var2)).toString();
            if (var2 != this.elements.size() - 1) {
                var1 = var1 + " ";
            }
        }

        return var1;
    }

    private boolean hasPositionElement() {
        for (VertexFormatElement var2 : this.elements) {
            if (var2.isPosition()) {
                return true;
            }
        }

        return false;
    }

    public int getVertexSize() {
        return this.size;
    }

    public List getElements() {
        return this.elements;
    }

    public int getElementCount() {
        return this.elements.size();
    }

    public VertexFormatElement getElement(int var1) {
        return (VertexFormatElement)this.elements.get(var1);
    }

    public int getUvOffset(int var1) {
        return (Integer)this.offsets.get(var1);
    }
}

