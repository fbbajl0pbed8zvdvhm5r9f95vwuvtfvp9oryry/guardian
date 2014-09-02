package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_2524 {
    FLOAT(4, "Float", 5126),
    UBYTE(1, "Unsigned Byte", 5121),
    BYTE(1, "Byte", 5120),
    USHORT(2, "Unsigned Short", 5123),
    SHORT(2, "Short", 5122),
    UINT(4, "Unsigned Int", 5125),
    INT(4, "Int", 5124);

    private final int field_11243;
    private final String field_11244;
    private final int field_11245;

    class_2524(int var3, String var4, int var5) {
        this.field_11243 = var3;
        this.field_11244 = var4;
        this.field_11245 = var5;
    }

    public int method_10354() {
        return this.field_11243;
    }

    public String method_10355() {
        return this.field_11244;
    }

    public int method_10356() {
        return this.field_11245;
    }
}

