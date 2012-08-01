package net.minecraft.client;

import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_310 extends HashMap {
    class_310(class_309 var1) {
        this.field_875 = var1;

        for (class_281 var3 : class_309.method_758(this.field_875)) {
            this.put(var3.method_694(), var3.method_696());
        }
    }
}

