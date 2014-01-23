import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cax {
    private String a;
    private String b;

    public static cax a(String var0) {
        cax var1 = new cax();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.a = var3.get("statusMessage").isJsonNull() ? null : var3.get("statusMessage").getAsString();
            var1.b = var3.get("buyLink").isJsonNull() ? null : var3.get("buyLink").getAsString();
        } catch (Exception var4) {
        }

        return var1;
    }

    public String a() {
        return this.a;
    }

    public String b() {
        return this.b;
    }
}

