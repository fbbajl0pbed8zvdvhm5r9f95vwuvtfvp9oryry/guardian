package net.minecraft.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5082 extends class_5080 {
    private static final Logger field_22904 = LogManager.getLogger();
    public List field_22903;

    public static class_5082 method_22346(String var0) {
        class_5082 var1 = new class_5082();
        var1.field_22903 = new ArrayList();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("templates").isJsonArray()) {
                Iterator var4 = var3.get("templates").getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var1.field_22903.add(class_5081.method_22345(((JsonElement)var4.next()).getAsJsonObject()));
                }
            }
        } catch (Exception var5) {
            field_22904.error("Could not parse WorldTemplateList: " + var5.getMessage());
        }

        return var1;
    }
}

