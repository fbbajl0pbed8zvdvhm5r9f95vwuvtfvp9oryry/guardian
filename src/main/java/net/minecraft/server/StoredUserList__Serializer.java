package net.minecraft.server;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

class StoredUserList__Serializer implements JsonDeserializer, JsonSerializer {
    private StoredUserList__Serializer(StoredUserList var1) {
        this.f_48852447 = var1;
    }

    public JsonElement serialize(StoredUserEntry var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var1.serialize(var4);
        return var4;
    }

    public StoredUserEntry deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            JsonObject var4 = var1.getAsJsonObject();
            return this.f_48852447.deserialize(var4);
        } else {
            return null;
        }
    }
}

