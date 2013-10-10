package net.minecraft.server;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;

public class ServerStatus__Version__Serializer implements JsonDeserializer, JsonSerializer {
    public ServerStatus__Version deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = JsonUtils.asJsonObject(var1, "version");
        return new ServerStatus__Version(JsonUtils.getString(var4, "name"), JsonUtils.getInteger(var4, "protocol"));
    }

    public JsonElement serialize(ServerStatus__Version var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("name", var1.getName());
        var4.addProperty("protocol", var1.getProtocol());
        return var4;
    }
}

