package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5061 extends class_5060 {
    public class_5061(String var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public class_5061 method_22309() {
        try {
            this.field_22837.setDoOutput(true);
            this.field_22837.setRequestMethod("DELETE");
            this.field_22837.connect();
            return this;
        } catch (Exception var2) {
            throw new class_5083("Failed URL: " + this.field_22838, var2);
        }
    }
}

