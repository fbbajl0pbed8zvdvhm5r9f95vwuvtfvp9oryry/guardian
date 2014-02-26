package net.minecraft.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5066 {
    private static final Logger field_22849 = LogManager.getLogger();
    public List field_22848;

    public static class_5066 method_22315(String var0) {
        JsonParser var1 = new JsonParser();
        class_5066 var2 = new class_5066();
        var2.field_22848 = new ArrayList();

        try {
            JsonElement var3 = var1.parse(var0).getAsJsonObject().get("backups");
            if (var3.isJsonArray()) {
                Iterator var4 = var3.getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var2.field_22848.add(class_5065.method_22313((JsonElement)var4.next()));
                }
            }
        } catch (Exception var5) {
            field_22849.error("Could not parse BackupList: " + var5.getMessage());
        }

        return var2;
    }
}

