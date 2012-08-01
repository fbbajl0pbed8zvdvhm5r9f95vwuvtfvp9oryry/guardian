package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_295 extends class_294 {
    private static final class_273 field_857 = new class_270();

    static class_295 method_721(class_293 var0, Object[] var1, class_311 var2) {
        return new class_295(var0, var1, var2);
    }

    private class_295(class_293 var1, Object[] var2, class_311 var3) {
        super(method_723(var1, var2, var3));
    }

    private static String method_723(class_293 var0, Object[] var1, class_311 var2) {
        return "Failed to find "
            + var0.field_855.toString()
            + " at ["
            + class_293.method_719(var0.field_856)
            + "] while resolving ["
            + method_722(var1)
            + "] in "
            + field_857.method_683(var2)
            + ".";
    }

    private static String method_722(Object[] var0) {
        StringBuilder var1 = new StringBuilder();
        boolean var2 = true;

        for (Object var6 : var0) {
            if (!var2) {
                var1.append(".");
            }

            var2 = false;
            if (var6 instanceof String) {
                var1.append("\"").append(var6).append("\"");
            } else {
                var1.append(var6);
            }
        }

        return var1.toString();
    }
}

