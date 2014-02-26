package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5077 {
    private static final Logger field_22888 = LogManager.getLogger();
    private String field_22889;
    private String field_22890;

    public static class_5077 method_22340(String var0) {
        class_5077 var1 = new class_5077();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.field_22889 = class_5086.method_22350("statusMessage", var3, null);
            var1.field_22890 = class_5086.method_22350("buyLink", var3, null);
        } catch (Exception var4) {
            field_22888.error("Could not parse RealmsState: " + var4.getMessage());
        }

        return var1;
    }

    public String method_22339() {
        return this.field_22889;
    }

    public String method_22341() {
        return this.field_22890;
    }
}

