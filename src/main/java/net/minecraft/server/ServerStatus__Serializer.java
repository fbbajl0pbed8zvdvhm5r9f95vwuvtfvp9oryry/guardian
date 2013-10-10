package net.minecraft.server;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;

public class ServerStatus__Serializer implements JsonDeserializer, JsonSerializer {
    public ServerStatus deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = JsonUtils.asJsonObject(var1, "status");
        ServerStatus var5 = new ServerStatus();
        if (var4.has("description")) {
            var5.setDescription(var3.deserialize(var4.get("description"), Text.class));
        }

        if (var4.has("players")) {
            var5.setPlayers(var3.deserialize(var4.get("players"), ServerStatus__Players.class));
        }

        if (var4.has("version")) {
            var5.setVersion(var3.deserialize(var4.get("version"), ServerStatus__Version.class));
        }

        if (var4.has("favicon")) {
            var5.setFavicon(JsonUtils.getString(var4, "favicon"));
        }

        return var5;
    }

    public JsonElement serialize(ServerStatus var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        if (var1.getDescription() != null) {
            var4.add("description", var3.serialize(var1.getDescription()));
        }

        if (var1.getPlayers() != null) {
            var4.add("players", var3.serialize(var1.getPlayers()));
        }

        if (var1.getVersion() != null) {
            var4.add("version", var3.serialize(var1.getVersion()));
        }

        if (var1.getFavicon() != null) {
            var4.addProperty("favicon", var1.getFavicon());
        }

        return var4;
    }
}

