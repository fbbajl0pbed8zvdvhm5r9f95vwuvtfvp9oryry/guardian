import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cau extends caz {
    public List a;

    public static cau a(String var0) {
        cau var1 = new cau();
        var1.a = Lists.newArrayList();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("servers").isJsonArray()) {
                JsonArray var4 = var3.get("servers").getAsJsonArray();
                Iterator var5 = var4.iterator();

                while (var5.hasNext()) {
                    var1.a.add(car.a(((JsonElement)var5.next()).getAsJsonObject()));
                }
            }
        } catch (JsonIOException var6) {
        } catch (JsonSyntaxException var7) {
        }

        return var1;
    }
}

