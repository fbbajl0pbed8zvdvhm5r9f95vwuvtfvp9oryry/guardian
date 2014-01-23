import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cba extends caz {
    public String a;
    public String b;
    public String c;
    public String d;

    public static cba a(JsonObject var0) {
        cba var1 = new cba();

        try {
            var1.a = var0.get("id").getAsString();
            var1.b = var0.get("name").getAsString();
            var1.c = var0.get("version").getAsString();
            var1.d = var0.get("author").getAsString();
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

