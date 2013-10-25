package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5062 extends class_5060 {
    public class_5062(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public class_5062 method_22310() {
        try {
            this.field_22837.setDoInput(true);
            this.field_22837.setDoOutput(true);
            this.field_22837.setUseCaches(false);
            this.field_22837.setRequestMethod("GET");
            return this;
        } catch (Exception var2) {
            throw new class_5083("Failed URL: " + this.field_22838, var2);
        }
    }
}

