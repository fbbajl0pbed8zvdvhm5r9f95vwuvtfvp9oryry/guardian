import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cat extends caz {
    public String a;

    public static cat a(String var0) {
        JsonParser var1 = new JsonParser();
        cat var2 = new cat();

        try {
            JsonObject var3 = var1.parse(var0).getAsJsonObject();
            var2.a = var3.get("address").getAsString();
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var2;
    }
}

