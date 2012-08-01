package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_313 implements class_288 {
    private final String field_877;

    class_313(String var1) {
        this.field_877 = var1;
    }

    public class_312 method_760() {
        return class_297.method_726(this.field_877);
    }
}

