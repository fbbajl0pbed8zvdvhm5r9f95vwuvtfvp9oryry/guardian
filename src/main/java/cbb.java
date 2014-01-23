import com.google.common.collect.Lists;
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
public class cbb extends caz {
    public List a;

    public static cbb a(String var0) {
        cbb var1 = new cbb();
        var1.a = Lists.newArrayList();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("templates").isJsonArray()) {
                Iterator var4 = var3.get("templates").getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var1.a.add(cba.a(((JsonElement)var4.next()).getAsJsonObject()));
                }
            }
        } catch (JsonIOException var5) {
        } catch (JsonSyntaxException var6) {
        }

        return var1;
    }
}

