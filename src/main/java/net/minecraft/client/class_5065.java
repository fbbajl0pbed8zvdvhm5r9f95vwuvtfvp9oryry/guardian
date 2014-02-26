package net.minecraft.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5086;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5065 extends class_5080 {
    private static final Logger field_22847 = LogManager.getLogger();
    public String field_22842;
    public Date field_22843;
    public long field_22844;
    public Map field_22845 = new HashMap();
    public Map field_22846 = new HashMap();

    public static class_5065 method_22313(JsonElement var0) {
        JsonObject var1 = var0.getAsJsonObject();
        class_5065 var2 = new class_5065();

        try {
            var2.field_22842 = class_5086.method_22350("backupId", var1, "");
            var2.field_22843 = class_5086.method_22347("lastModifiedDate", var1);
            var2.field_22844 = class_5086.method_22349("size", var1, 0L);
            if (var1.has("metadata")) {
                JsonObject var3 = var1.getAsJsonObject("metadata");

                for (Entry var6 : var3.entrySet()) {
                    if (!((JsonElement)var6.getValue()).isJsonNull()) {
                        var2.field_22845.put(method_22314((String)var6.getKey()), ((JsonElement)var6.getValue()).getAsString());
                    }
                }
            }
        } catch (Exception var7) {
            field_22847.error("Could not parse Backup: " + var7.getMessage());
        }

        return var2;
    }

    private static String method_22314(String var0) {
        String[] var1 = var0.split("_");
        StringBuilder var2 = new StringBuilder();

        for (String var6 : var1) {
            if (var6 != null && var6.length() >= 1) {
                if (var6.equals("of")) {
                    var2.append(var6).append(" ");
                } else {
                    char var7 = Character.toUpperCase(var6.charAt(0));
                    var2.append(var7).append(var6.substring(1, var6.length())).append(" ");
                }
            }
        }

        return var2.toString();
    }
}

