package net.minecraft.client.render.vertex;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VertexFormat {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List elements = Lists.newArrayList();
    private final List offsets = Lists.newArrayList();
    private int size = 0;
    private int colorOffset = -1;
    private List offsetsUv = Lists.newArrayList();
    private int normalOffset = -1;

    public VertexFormat(VertexFormat var1) {
        this();

        for (int var2 = 0; var2 < var1.getElementCount(); var2++) {
            this.add(var1.getElement(var2));
        }

        this.size = var1.getVertexSize();
    }

    public VertexFormat() {
    }

    public void clear() {
        this.elements.clear();
        this.offsets.clear();
        this.colorOffset = -1;
        this.offsetsUv.clear();
        this.normalOffset = -1;
        this.size = 0;
    }

    public void add(VertexFormatElement var1) {
        if (var1.isPosition() && this.hasPositionElement()) {
            LOGGER.warn("VertexFormat error: Trying to add a position VertexFormatElement when one already exists, ignoring.");
        } else {
            this.elements.add(var1);
            this.offsets.add(this.size);
            switch (var1.getUsage()) {
                case NORMAL:
                    this.normalOffset = this.size;
                    break;
                case COLOR:
                    this.colorOffset = this.size;
                    break;
                case UV:
                    this.offsetsUv.add(var1.getIndex(), this.size);
            }

            this.size = this.size + var1.getByteSize();
        }
    }

    public boolean hasNormal() {
        return this.normalOffset >= 0;
    }

    public int getNormalOffset() {
        return this.normalOffset;
    }

    public boolean hasColor() {
        return this.colorOffset >= 0;
    }

    public int getColorOffset() {
        return this.colorOffset;
    }

    public boolean hasUv(int var1) {
        return this.offsetsUv.size() - 1 >= var1;
    }

    public int getUvOffset(int var1) {
        return (Integer)this.offsetsUv.get(var1);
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
        int var1 = 0;

        for (int var2 = this.elements.size(); var1 < var2; var1++) {
            VertexFormatElement var3 = (VertexFormatElement)this.elements.get(var1);
            if (var3.isPosition()) {
                return true;
            }
        }

        return false;
    }

    public int getIntSize() {
        return this.getVertexSize() / 4;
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

    public int getOffset(int var1) {
        return (Integer)this.offsets.get(var1);
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            VertexFormat var2 = (VertexFormat)var1;
            if (this.size != var2.size) {
                return false;
            } else {
                return !this.elements.equals(var2.elements) ? false : this.offsets.equals(var2.offsets);
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.elements.hashCode();
        var1 = 31 * var1 + this.offsets.hashCode();
        return 31 * var1 + this.size;
    }
}

