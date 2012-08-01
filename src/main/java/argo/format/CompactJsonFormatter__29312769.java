package argo.format;

import argo.jdom.JsonNodeType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class CompactJsonFormatter__29312769 {
    static {
        try {
            f_09239599[JsonNodeType.ARRAY.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            f_09239599[JsonNodeType.OBJECT.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_09239599[JsonNodeType.STRING.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_09239599[JsonNodeType.NUMBER.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_09239599[JsonNodeType.FALSE.ordinal()] = 5;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_09239599[JsonNodeType.TRUE.ordinal()] = 6;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_09239599[JsonNodeType.NULL.ordinal()] = 7;
        } catch (NoSuchFieldError var1) {
        }
    }
}

