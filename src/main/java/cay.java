import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cay extends caz {
    public long a;
    public int b;

    public static cay a(String var0) {
        cay var1 = new cay();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.a = var3.get("startDate").getAsLong();
            var1.b = var3.get("daysLeft").getAsInt();
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var1;
    }
}

