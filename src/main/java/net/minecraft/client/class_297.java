package net.minecraft.client;

import java.util.Arrays;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_297 {
    public static class_287 method_724() {
        return class_280.field_841;
    }

    public static class_287 method_729() {
        return class_280.field_842;
    }

    public static class_287 method_731() {
        return class_280.field_843;
    }

    public static class_312 method_726(String var0) {
        return new class_312(var0);
    }

    public static class_287 method_730(String var0) {
        return new class_306(var0);
    }

    public static class_311 method_725(Iterable var0) {
        return new class_277(var0);
    }

    public static class_311 method_728(class_287... var0) {
        return method_725(Arrays.asList(var0));
    }

    public static class_311 method_727(Map var0) {
        return new class_308(var0);
    }
}

