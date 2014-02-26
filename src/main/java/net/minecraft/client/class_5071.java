package net.minecraft.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5086;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5071 extends class_5080 {
    private static final Logger field_22875 = LogManager.getLogger();
    public String field_22874;

    public static class_5071 method_22329(String var0) {
        JsonParser var1 = new JsonParser();
        class_5071 var2 = new class_5071();

        try {
            JsonObject var3 = var1.parse(var0).getAsJsonObject();
            var2.field_22874 = class_5086.method_22350("address", var3, null);
        } catch (Exception var4) {
            field_22875.error("Could not parse McoServerAddress: " + var4.getMessage());
        }

        return var2;
    }
}

