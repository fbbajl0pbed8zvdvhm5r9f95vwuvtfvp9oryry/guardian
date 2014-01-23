import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cap extends caz {
    public String a;
    public Date b;
    public long c;

    public static cap a(JsonElement var0) {
        JsonObject var1 = var0.getAsJsonObject();
        cap var2 = new cap();

        try {
            var2.a = var1.get("backupId").getAsString();
            var2.b = new Date(Long.parseLong(var1.get("lastModifiedDate").getAsString()));
            var2.c = Long.parseLong(var1.get("size").getAsString());
        } catch (IllegalArgumentException var4) {
        }

        return var2;
    }
}

