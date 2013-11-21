package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5077 {
    private String field_22889;
    private String field_22890;

    public static class_5077 method_22340(String var0) {
        class_5077 var1 = new class_5077();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.field_22889 = var3.get("statusMessage").isJsonNull() ? null : var3.get("statusMessage").getAsString();
            var1.field_22890 = var3.get("buyLink").isJsonNull() ? null : var3.get("buyLink").getAsString();
        } catch (Exception var4) {
        }

        return var1;
    }

    public String method_22339() {
        return this.field_22889;
    }

    public String method_22341() {
        return this.field_22890;
    }
}

