package net.minecraft.client;

import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5078 extends class_5080 {
    public long field_22891;
    public int field_22892;

    public static class_5078 method_22342(String var0) {
        class_5078 var1 = new class_5078();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.field_22891 = var3.get("startDate").getAsLong();
            var1.field_22892 = var3.get("daysLeft").getAsInt();
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var1;
    }
}

