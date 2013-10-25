package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.Text;
import net.minecraft.util.JsonHelper;

public class class_2084 implements JsonDeserializer, JsonSerializer {
    public ServerMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = JsonHelper.asObject(var1, "status");
        ServerMetadata var5 = new ServerMetadata();
        if (var4.has("description")) {
            var5.setDescription(var3.deserialize(var4.get("description"), Text.class));
        }

        if (var4.has("players")) {
            var5.method_8072(var3.deserialize(var4.get("players"), class_2082.class));
        }

        if (var4.has("version")) {
            var5.method_8073(var3.deserialize(var4.get("version"), class_2085.class));
        }

        if (var4.has("favicon")) {
            var5.setFavicon(JsonHelper.getString(var4, "favicon"));
        }

        return var5;
    }

    public JsonElement serialize(ServerMetadata var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        if (var1.getDescription() != null) {
            var4.add("description", var3.serialize(var1.getDescription()));
        }

        if (var1.method_8074() != null) {
            var4.add("players", var3.serialize(var1.method_8074()));
        }

        if (var1.method_8075() != null) {
            var4.add("version", var3.serialize(var1.method_8075()));
        }

        if (var1.getFavicon() != null) {
            var4.addProperty("favicon", var1.getFavicon());
        }

        return var4;
    }
}

