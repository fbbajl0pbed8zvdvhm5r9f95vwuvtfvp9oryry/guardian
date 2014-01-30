package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VertexFormatElement {
    private static final Logger LOGGER = LogManager.getLogger();
    private final int type;
    private final int usage;
    private int index;
    private int count;
    private int formatSize;

    @Override
    public int hashCode() {
        return this.usage & 15 | this.type << 4 | this.count - 1 << 7 | this.index << 9;
    }

    public static int getTypeSize(int var0) {
        switch (var0) {
            case 0:
            case 5:
            case 6:
                return 4;
            case 1:
            case 2:
                return 1;
            case 3:
            case 4:
                return 2;
            default:
                return -1;
        }
    }

    public VertexFormatElement(int var1, int var2, int var3, int var4) {
        if (!this.supportsUsage(var1, var3)) {
            LOGGER.warn("Multiple vertex elements of the same type other than UVs are not supported. Forcing type to UV.");
            this.usage = 3;
        } else {
            this.usage = var3 & 65535;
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

    private final boolean supportsUsage(int var1, int var2) {
        return var1 == 0 || (var2 & 65535) == 3;
    }

    public final int getUsage() {
        return this.usage;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getIndex() {
        return this.index;
    }

    public final int getGlCode() {
        switch (this.type) {
            case 0:
                return 5126;
            case 1:
                return 5121;
            case 2:
                return 5120;
            case 3:
                return 5123;
            case 4:
                return 5122;
            case 5:
                return 5125;
            case 6:
                return 5124;
            default:
                return 5126;
        }
    }

    public static String getTypeName(int var0) {
        switch (var0) {
            case 0:
                return "Float";
            case 1:
                return "Unsigned Byte";
            case 2:
                return "Byte";
            case 3:
                return "Unsigned Short";
            case 4:
                return "Short";
            case 5:
                return "Unsigned Int";
            case 6:
                return "Int";
            default:
                return "Unknown";
        }
    }

    public static String getUsageName(int var0) {
        switch (var0 & -2147418113) {
            case -2147483645:
                return "UVRecalc Side " + ((var0 & 2147418112) >> 16);
            case 0:
                return "Position";
            case 1:
                return "Normal";
            case 2:
                return "Vertex Color";
            case 3:
                return "UV";
            case 4:
                return "Mat Index";
            case 5:
                return "Blend Weight";
            default:
                return "Unknown";
        }
    }

    @Override
    public String toString() {
        return this.count + "," + getUsageName(this.usage) + "," + getTypeName(this.type);
    }

    public final int getByteSize() {
        return getTypeSize(this.type) * this.count;
    }

    public final boolean isPosition() {
        return this.usage == 0;
    }
}

