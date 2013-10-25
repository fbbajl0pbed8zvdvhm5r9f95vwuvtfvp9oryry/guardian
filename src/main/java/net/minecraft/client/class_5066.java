package net.minecraft.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5066 {
    public List field_22848;

    public static class_5066 method_22315(String var0) {
        JsonParser var1 = new JsonParser();
        class_5066 var2 = new class_5066();
        var2.field_22848 = new ArrayList();

        try {
            JsonElement var3 = var1.parse(var0).getAsJsonObject().get("backups");
            if (var3.isJsonArray()) {
                Iterator var4 = var3.getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var2.field_22848.add(class_5065.method_22313((JsonElement)var4.next()));
                }
            }
        } catch (JsonIOException var5) {
        } catch (JsonSyntaxException var6) {
        }

        return var2;
    }
}

