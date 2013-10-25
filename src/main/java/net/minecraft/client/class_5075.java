package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5075 extends class_5080 {
    public List field_22883 = Lists.newArrayList();

    public static class_5075 method_22333(String var0) {
        class_5075 var1 = new class_5075();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("invites").isJsonArray()) {
                Iterator var4 = var3.get("invites").getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var1.field_22883.add(class_5074.method_22332(((JsonElement)var4.next()).getAsJsonObject()));
                }
            }
        } catch (JsonIOException var5) {
        } catch (JsonSyntaxException var6) {
        }

        return var1;
    }
}

