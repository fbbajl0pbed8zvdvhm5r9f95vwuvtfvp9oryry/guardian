package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class NameTransformer {
    public static final NameTransformer NOP = new NameTransformer$1();

    protected NameTransformer() {
    }

    public static NameTransformer simpleTransformer(String var0, String var1) {
        boolean var2 = var0 != null && var0.length() > 0;
        boolean var3 = var1 != null && var1.length() > 0;
        if (var2) {
            return var3 ? new NameTransformer$2(var0, var1) : new NameTransformer$3(var0);
        } else {
            return var3 ? new NameTransformer$4(var1) : NOP;
        }
    }

    public static NameTransformer chainedTransformer(NameTransformer var0, NameTransformer var1) {
        return new NameTransformer$Chained(var0, var1);
    }

    public abstract String transform(String string);

    public abstract String reverse(String string);
}

