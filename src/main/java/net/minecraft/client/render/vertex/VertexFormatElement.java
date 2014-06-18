package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VertexFormatElement {
    private static final Logger LOGGER = LogManager.getLogger();
    private final VertexFormatElement__Type type;
    private final VertexFormatElement__Usage usage;
    private int index;
    private int count;
    private int formatSize;

    public VertexFormatElement(int var1, VertexFormatElement__Type var2, VertexFormatElement__Usage var3, int var4) {
        if (!this.supportsUsage(var1, var3)) {
            LOGGER.warn("Multiple vertex elements of the same type other than UVs are not supported. Forcing type to UV.");
            this.usage = VertexFormatElement__Usage.UV;
        } else {
            this.usage = var3;
        }

        this.type = var2;
        this.index = var1;
        this.count = var4;
        this.formatSize = 0;
    }

    public void setFormatSize(int var1) {
        this.formatSize = var1;
    }

    public int getFormatSize() {
        return this.formatSize;
    }

    private final boolean supportsUsage(int var1, VertexFormatElement__Usage var2) {
        return var1 == 0 || var2 == VertexFormatElement__Usage.UV;
    }

    public final VertexFormatElement__Type getType() {
        return this.type;
    }

    public final VertexFormatElement__Usage getUsage() {
        return this.usage;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getIndex() {
        return this.index;
    }

    @Override
    public String toString() {
        return this.count + "," + this.usage.getName() + "," + this.type.getName();
    }

    public final int getByteSize() {
        return this.type.getSize() * this.count;
    }

    public final boolean isPosition() {
        return this.usage == VertexFormatElement__Usage.POSITION;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            VertexFormatElement var2 = (VertexFormatElement)var1;
            if (this.count != var2.count) {
                return false;
            } else if (this.index != var2.index) {
                return false;
            } else if (this.formatSize != var2.formatSize) {
                return false;
            } else {
                return this.type != var2.type ? false : this.usage == var2.usage;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.type.hashCode();
        var1 = 31 * var1 + this.usage.hashCode();
        var1 = 31 * var1 + this.index;
        var1 = 31 * var1 + this.count;
        return 31 * var1 + this.formatSize;
    }
}

