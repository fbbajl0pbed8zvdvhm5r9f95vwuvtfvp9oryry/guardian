package net.minecraft.client.render;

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
    private final List positions = Lists.newArrayList();
    private int size = 0;
    private int colorIndex = -1;
    private List uvIndices = Lists.newArrayList();
    private int normalIndex = -1;

    public VertexFormat(VertexFormat var1) {
        this();

        for (int var2 = 0; var2 < var1.getSize(); var2++) {
            this.method_10334(var1.get(var2));
        }

        this.size = var1.getVertexSize();
    }

    public VertexFormat() {
    }

    public void method_21815() {
        this.elements.clear();
        this.positions.clear();
        this.colorIndex = -1;
        this.uvIndices.clear();
        this.normalIndex = -1;
        this.size = 0;
    }

    public void method_10334(VertexFormatElement var1) {
        if (var1.isPosition() && this.hasPosition()) {
            LOGGER.warn("VertexFormat error: Trying to add a position VertexFormatElement when one already exists, ignoring.");
        } else {
            this.elements.add(var1);
            this.positions.add(this.size);
            switch (var1.method_10349()) {
                case NORMAL:
                    this.normalIndex = this.size;
                    break;
                case COLOR:
                    this.colorIndex = this.size;
                    break;
                case UV:
                    this.uvIndices.add(var1.getIndex(), this.size);
            }

            this.size = this.size + var1.getSize();
        }
    }

    public boolean method_21817() {
        return this.normalIndex >= 0;
    }

    public int getNormalIndex() {
        return this.normalIndex;
    }

    public boolean method_21818() {
        return this.colorIndex >= 0;
    }

    public int getColorIndex() {
        return this.colorIndex;
    }

    public boolean method_21816(int var1) {
        return this.uvIndices.size() - 1 >= var1;
    }

    public int getUvIndex(int var1) {
        return (Integer)this.uvIndices.get(var1);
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

    private boolean hasPosition() {
        int var1 = 0;

        for (int var2 = this.elements.size(); var1 < var2; var1++) {
            VertexFormatElement var3 = (VertexFormatElement)this.elements.get(var1);
            if (var3.isPosition()) {
                return true;
            }
        }

        return false;
    }

    public int getVertexSizeInteger() {
        return this.getVertexSize() / 4;
    }

    public int getVertexSize() {
        return this.size;
    }

    public List getElements() {
        return this.elements;
    }

    public int getSize() {
        return this.elements.size();
    }

    public VertexFormatElement get(int var1) {
        return (VertexFormatElement)this.elements.get(var1);
    }

    public int getIndex(int var1) {
        return (Integer)this.positions.get(var1);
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
                return !this.elements.equals(var2.elements) ? false : this.positions.equals(var2.positions);
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.elements.hashCode();
        var1 = 31 * var1 + this.positions.hashCode();
        return 31 * var1 + this.size;
    }
}

