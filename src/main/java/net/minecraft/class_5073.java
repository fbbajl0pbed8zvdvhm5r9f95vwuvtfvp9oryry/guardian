package net.minecraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5073 {
    public Set field_22878 = new HashSet();

    public static class_5073 method_22331(String var0) {
        class_5073 var1 = new class_5073();
        JsonParser var2 = new JsonParser();

        try {
            JsonElement var3 = var2.parse(var0);
            JsonObject var4 = var3.getAsJsonObject();
            JsonElement var5 = var4.get("ops");
            if (var5.isJsonArray()) {
                for (JsonElement var7 : var5.getAsJsonArray()) {
                    var1.field_22878.add(var7.getAsString());
                }
            }
        } catch (Exception var8) {
        }

        return var1;
    }
}

