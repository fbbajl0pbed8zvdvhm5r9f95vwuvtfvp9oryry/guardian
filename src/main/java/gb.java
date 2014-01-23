import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class gb implements JsonDeserializer, JsonSerializer {
    public fz a(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            fz var4 = new fz();
            JsonObject var5 = var1.getAsJsonObject();
            if (var5.has("bold")) {
                fz.a(var4, var5.get("bold").getAsBoolean());
            }

            if (var5.has("italic")) {
                fz.b(var4, var5.get("italic").getAsBoolean());
            }

            if (var5.has("underlined")) {
                fz.c(var4, var5.get("underlined").getAsBoolean());
            }

            if (var5.has("strikethrough")) {
                fz.d(var4, var5.get("strikethrough").getAsBoolean());
            }

            if (var5.has("obfuscated")) {
                fz.e(var4, var5.get("obfuscated").getAsBoolean());
            }

            if (var5.has("color")) {
                fz.a(var4, var3.deserialize(var5.get("color"), a.class));
            }

            if (var5.has("insertion")) {
                fz.a(var4, var5.get("insertion").getAsString());
            }

            if (var5.has("clickEvent")) {
                JsonObject var6 = var5.getAsJsonObject("clickEvent");
                fu var7 = fu.a(var6.getAsJsonPrimitive("action").getAsString());
                String var8 = var6.getAsJsonPrimitive("value").getAsString();
                if (var7 != null && var8 != null && var7.a()) {
                    fz.a(var4, new ft(var7, var8));
                }
            }

            if (var5.has("hoverEvent")) {
                JsonObject var9 = var5.getAsJsonObject("hoverEvent");
                fy var10 = fy.a(var9.getAsJsonPrimitive("action").getAsString());
                fv var11 = var3.deserialize(var9.get("value"), fv.class);
                if (var10 != null && var11 != null && var10.a()) {
                    fz.a(var4, new fx(var10, var11));
                }
            }

            return var4;
        } else {
            return null;
        }
    }

    public JsonElement a(fz var1, Type var2, JsonSerializationContext var3) {
        if (var1.g()) {
            return null;
        }

        JsonObject var4 = new JsonObject();
        if (fz.b(var1) != null) {
            var4.addProperty("bold", fz.b(var1));
        }

        if (fz.c(var1) != null) {
            var4.addProperty("italic", fz.c(var1));
        }

        if (fz.d(var1) != null) {
            var4.addProperty("underlined", fz.d(var1));
        }

        if (fz.e(var1) != null) {
            var4.addProperty("strikethrough", fz.e(var1));
        }

        if (fz.f(var1) != null) {
            var4.addProperty("obfuscated", fz.f(var1));
        }

        if (fz.g(var1) != null) {
            var4.add("color", var3.serialize(fz.g(var1)));
        }

        if (fz.h(var1) != null) {
            var4.add("insertion", var3.serialize(fz.h(var1)));
        }

        if (fz.i(var1) != null) {
            JsonObject var5 = new JsonObject();
            var5.addProperty("action", fz.i(var1).a().b());
            var5.addProperty("value", fz.i(var1).b());
            var4.add("clickEvent", var5);
        }

        if (fz.j(var1) != null) {
            JsonObject var6 = new JsonObject();
            var6.addProperty("action", fz.j(var1).a().b());
            var6.add("value", var3.serialize(fz.j(var1).b()));
            var4.add("hoverEvent", var6);
        }

        return var4;
    }
}

