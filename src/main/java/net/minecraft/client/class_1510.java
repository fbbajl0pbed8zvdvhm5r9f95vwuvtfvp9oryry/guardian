package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1510 extends class_1508 {
    public class_1510(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public class_1510 method_5109() {
        try {
            this.field_5899.setDoInput(true);
            this.field_5899.setDoOutput(true);
            this.field_5899.setUseCaches(false);
            this.field_5899.setRequestMethod("GET");
            return this;
        } catch (Exception var2) {
            throw new class_1507("Failed URL: " + this.field_5900, var2);
        }
    }
}

