import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class byi implements JsonDeserializer {
    public byf a(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = pl.l(var1, "entry");
        byf var5 = new byf();
        var5.a(pl.a(var4, "replace", false));
        bye var6 = bye.a(pl.a(var4, "category", bye.a.a()));
        var5.a(var6);
        Validate.notNull(var6, "Invalid category");
        if (var4.has("sounds")) {
            JsonArray var7 = pl.t(var4, "sounds");

            for (int var8 = 0; var8 < var7.size(); var8++) {
                JsonElement var9 = var7.get(var8);
                byg var10 = new byg();
                if (pl.a(var9)) {
                    var10.a(pl.a(var9, "sound"));
                } else {
                    JsonObject var11 = pl.l(var9, "sound");
                    var10.a(pl.h(var11, "name"));
                    if (var11.has("type")) {
                        byh var12 = byh.a(pl.h(var11, "type"));
                        Validate.notNull(var12, "Invalid type");
                        var10.a(var12);
                    }

                    if (var11.has("volume")) {
                        float var13 = pl.k(var11, "volume");
                        Validate.isTrue(var13 > 0.0F, "Invalid volume");
                        var10.a(var13);
                    }

                    if (var11.has("pitch")) {
                        float var14 = pl.k(var11, "pitch");
                        Validate.isTrue(var14 > 0.0F, "Invalid pitch");
                        var10.b(var14);
                    }

                    if (var11.has("weight")) {
                        int var15 = pl.m(var11, "weight");
                        Validate.isTrue(var15 > 0, "Invalid weight");
                        var10.a(var15);
                    }

                    if (var11.has("stream")) {
                        var10.a(pl.i(var11, "stream"));
                    }
                }

                var5.a().add(var10);
            }
        }

        return var5;
    }
}

