package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1509 extends class_1508 {
    public class_1509(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public class_1509 method_5108() {
        try {
            this.field_5899.setDoOutput(true);
            this.field_5899.setRequestMethod("DELETE");
            this.field_5899.connect();
            return this;
        } catch (Exception var2) {
            throw new class_1507("Failed URL: " + this.field_5900, var2);
        }
    }
}

