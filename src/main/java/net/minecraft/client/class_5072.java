package net.minecraft.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5072 extends class_5080 {
    public List field_22876;

    public static class_5072 method_22330(String var0) {
        class_5072 var1 = new class_5072();
        var1.field_22876 = new ArrayList();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("servers").isJsonArray()) {
                JsonArray var4 = var3.get("servers").getAsJsonArray();
                Iterator var5 = var4.iterator();

                while (var5.hasNext()) {
                    var1.field_22876.add(class_5067.method_22320(((JsonElement)var5.next()).getAsJsonObject()));
                }
            }
        } catch (JsonIOException var6) {
        } catch (JsonSyntaxException var7) {
        }

        return var1;
    }
}

