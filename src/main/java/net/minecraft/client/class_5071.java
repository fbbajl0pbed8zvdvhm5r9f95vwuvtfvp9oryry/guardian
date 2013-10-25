package net.minecraft.client;

import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5071 extends class_5080 {
    public String field_22874;

    public static class_5071 method_22329(String var0) {
        JsonParser var1 = new JsonParser();
        class_5071 var2 = new class_5071();

        try {
            JsonObject var3 = var1.parse(var0).getAsJsonObject();
            var2.field_22874 = var3.get("address").getAsString();
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var2;
    }
}

