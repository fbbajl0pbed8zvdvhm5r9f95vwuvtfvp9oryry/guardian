import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class kw implements JsonDeserializer, JsonSerializer {
    public kv a(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = pl.l(var1, "version");
        return new kv(pl.h(var4, "name"), pl.m(var4, "protocol"));
    }

    public JsonElement a(kv var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("name", var1.a());
        var4.addProperty("protocol", var1.b());
        return var4;
    }
}

