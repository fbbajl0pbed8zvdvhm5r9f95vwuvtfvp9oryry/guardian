import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bxu extends bxi {
    public bxt a(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        HashSet var5 = Sets.newHashSet();

        for (Entry var7 : var4.entrySet()) {
            String var8 = (String)var7.getKey();
            JsonObject var9 = pl.l((JsonElement)var7.getValue(), "language");
            String var10 = pl.h(var9, "region");
            String var11 = pl.h(var9, "name");
            boolean var12 = pl.a(var9, "bidirectional", false);
            if (var10.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + var8 + "'->region: empty value");
            }

            if (var11.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + var8 + "'->name: empty value");
            }

            if (!var5.add(new bxf(var8, var10, var11, var12))) {
                throw new JsonParseException("Duplicate language->'" + var8 + "' defined");
            }
        }

        return new bxt(var5);
    }

    @Override
    public String a() {
        return "language";
    }
}

