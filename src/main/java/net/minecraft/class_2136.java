package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.server.ServerConfigEntry;
import net.minecraft.server.ServerConfigList;

class class_2136 implements JsonDeserializer, JsonSerializer {
    private class_2136(ServerConfigList var1) {
        this.field_9020 = var1;
    }

    public JsonElement serialize(ServerConfigEntry var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var1.serialize(var4);
        return var4;
    }

    public ServerConfigEntry deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            JsonObject var4 = var1.getAsJsonObject();
            return this.field_9020.fromJson(var4);
        } else {
            return null;
        }
    }
}

