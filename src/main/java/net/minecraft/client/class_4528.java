package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_4528 extends class_1519 {
    public String field_22354;
    public String field_22355;

    public static class_4528 method_21789(class_287 var0) {
        class_4528 var1 = new class_4528();
        var1.field_22354 = var0.method_704("locationId");
        var1.field_22355 = var0.method_704("locationName");
        return var1;
    }

    public static class_4528 method_21790(class_287 var0, String var1) {
        class_4528 var2 = new class_4528();
        var2.field_22354 = var0.method_704(var1, "locationId");
        var2.field_22355 = var0.method_704(var1, "locationName");
        return var2;
    }
}

