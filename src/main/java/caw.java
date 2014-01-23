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
public class caw extends caz {
    public List a = Lists.newArrayList();

    public static caw a(String var0) {
        caw var1 = new caw();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("invites").isJsonArray()) {
                Iterator var4 = var3.get("invites").getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var1.a.add(cav.a(((JsonElement)var4.next()).getAsJsonObject()));
                }
            }
        } catch (JsonIOException var5) {
        } catch (JsonSyntaxException var6) {
        }

        return var1;
    }
}

