import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Type;

public class kt implements JsonDeserializer, JsonSerializer {
    public ks a(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = pl.l(var1, "players");
        ks var5 = new ks(pl.m(var4, "max"), pl.m(var4, "online"));
        if (pl.d(var4, "sample")) {
            JsonArray var6 = pl.t(var4, "sample");
            if (var6.size() > 0) {
                GameProfile[] var7 = new GameProfile[var6.size()];

                for (int var8 = 0; var8 < var7.length; var8++) {
                    JsonObject var9 = pl.l(var6.get(var8), "player[" + var8 + "]");
                    var7[var8] = new GameProfile(pl.h(var9, "id"), pl.h(var9, "name"));
                }

                var5.a(var7);
            }
        }

        return var5;
    }

    public JsonElement a(ks var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("max", var1.a());
        var4.addProperty("online", var1.b());
        if (var1.c() != null && var1.c().length > 0) {
            JsonArray var5 = new JsonArray();

            for (int var6 = 0; var6 < var1.c().length; var6++) {
                JsonObject var7 = new JsonObject();
                var7.addProperty("id", var1.c()[var6].getId());
                var7.addProperty("name", var1.c()[var6].getName());
                var5.add(var7);
            }

            var4.add("sample", var5);
        }

        return var4;
    }
}

