import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cav extends caz {
    public String a;
    public String b;
    public String c;

    public static cav a(JsonObject var0) {
        cav var1 = new cav();

        try {
            var1.a = var0.get("invitationId").getAsString();
            var1.b = var0.get("worldName").getAsString();
            var1.c = var0.get("worldOwnerName").getAsString();
        } catch (Exception var3) {
        }

        return var1;
    }
}

