package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonHelper;

public class class_2086 implements JsonDeserializer, JsonSerializer {
    public class_2085 deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = JsonHelper.asObject(var1, "version");
        return new class_2085(JsonHelper.getString(var4, "name"), JsonHelper.getInt(var4, "protocol"));
    }

    public JsonElement serialize(class_2085 var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("name", var1.method_8085());
        var4.addProperty("protocol", var1.method_8086());
        return var4;
    }
}

