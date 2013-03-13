package net.minecraft.client;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_299 {
    public static class_298 method_740(Object... var0) {
        return method_741(var0, new class_298(new class_300()));
    }

    public static class_298 method_4923(Object... var0) {
        return method_741(var0, new class_298(new class_1476()));
    }

    public static class_298 method_4924(Object... var0) {
        return method_741(var0, new class_298(new class_1477()));
    }

    public static class_298 method_744(Object... var0) {
        return method_741(var0, new class_298(new class_304()));
    }

    public static class_298 method_745(Object... var0) {
        return method_741(var0, new class_298(new class_301()));
    }

    public static class_298 method_739(String var0) {
        return method_738(class_297.method_726(var0));
    }

    public static class_298 method_738(class_312 var0) {
        return new class_298(new class_302(var0));
    }

    public static class_298 method_743(String var0) {
        return method_745().method_733(method_739(var0));
    }

    public static class_298 method_736(int var0) {
        return new class_298(new class_303(var0));
    }

    public static class_298 method_742(int var0) {
        return method_744().method_733(method_736(var0));
    }

    private static class_298 method_741(Object[] var0, class_298 var1) {
        class_298 var2 = var1;

        for (int var3 = var0.length - 1; var3 >= 0; var3--) {
            if (var0[var3] instanceof Integer) {
                var2 = method_737(method_742((Integer)var0[var3]), var2);
            } else {
                if (!(var0[var3] instanceof String)) {
                    throw new IllegalArgumentException(
                        "Element ["
                            + var0[var3]
                            + "] of path elements"
                            + " ["
                            + Arrays.toString(var0)
                            + "] was of illegal type ["
                            + var0[var3].getClass().getCanonicalName()
                            + "]; only Integer and String are valid."
                    );
                }

                var2 = method_737(method_743((String)var0[var3]), var2);
            }
        }

        return var2;
    }

    private static class_298 method_737(class_298 var0, class_298 var1) {
        return new class_298(new class_274(var0, var1));
    }
}

