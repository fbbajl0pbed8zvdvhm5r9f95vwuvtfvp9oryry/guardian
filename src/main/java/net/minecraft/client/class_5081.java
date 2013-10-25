package net.minecraft.client;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5081 extends class_5080 {
    public String field_22898;
    public String field_22899;
    public String field_22900;
    public String field_22901;

    public static class_5081 method_22345(JsonObject var0) {
        class_5081 var1 = new class_5081();

        try {
            var1.field_22898 = var0.get("id").getAsString();
            var1.field_22899 = var0.get("name").getAsString();
            var1.field_22900 = var0.get("version").getAsString();
            var1.field_22901 = var0.get("author").getAsString();
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

