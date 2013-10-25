package net.minecraft.client;

import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5059 {
    private static Proxy field_22836;

    public static Proxy method_22290() {
        return field_22836;
    }

    public static void method_22291(Proxy var0) {
        if (field_22836 == null) {
            field_22836 = var0;
        }
    }
}

