package net.minecraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;
import java.util.UUID;
import net.minecraft.util.JsonHelper;

public class class_2083 implements JsonDeserializer, JsonSerializer {
    public class_2082 deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = JsonHelper.asObject(var1, "players");
        class_2082 var5 = new class_2082(JsonHelper.getInt(var4, "max"), JsonHelper.getInt(var4, "online"));
        if (JsonHelper.hasArray(var4, "sample")) {
            JsonArray var6 = JsonHelper.getArray(var4, "sample");
            if (var6.size() > 0) {
                GameProfile[] var7 = new GameProfile[var6.size()];

                for (int var8 = 0; var8 < var7.length; var8++) {
                    JsonObject var9 = JsonHelper.asObject(var6.get(var8), "player[" + var8 + "]");
                    String var10 = JsonHelper.getString(var9, "id");
                    var7[var8] = new GameProfile(UUID.fromString(var10), JsonHelper.getString(var9, "name"));
                }

                var5.method_8078(var7);
            }
        }

        return var5;
    }

    public JsonElement serialize(class_2082 var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("max", var1.method_8077());
        var4.addProperty("online", var1.method_8079());
        if (var1.method_8080() != null && var1.method_8080().length > 0) {
            JsonArray var5 = new JsonArray();

            for (int var6 = 0; var6 < var1.method_8080().length; var6++) {
                JsonObject var7 = new JsonObject();
                UUID var8 = var1.method_8080()[var6].getId();
                var7.addProperty("id", var8 == null ? "" : var8.toString());
                var7.addProperty("name", var1.method_8080()[var6].getName());
                var5.add(var7);
            }

            var4.add("sample", var5);
        }

        return var4;
    }
}

