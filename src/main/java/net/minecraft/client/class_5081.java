package net.minecraft.client;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5086;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5081 extends class_5080 {
    private static final Logger field_22902 = LogManager.getLogger();
    public String field_22898;
    public String field_22899;
    public String field_22900;
    public String field_22901;

    public static class_5081 method_22345(JsonObject var0) {
        class_5081 var1 = new class_5081();

        try {
            var1.field_22898 = class_5086.method_22350("id", var0, "");
            var1.field_22899 = class_5086.method_22350("name", var0, "");
            var1.field_22900 = class_5086.method_22350("version", var0, "");
            var1.field_22901 = class_5086.method_22350("author", var0, "");
        } catch (Exception var3) {
            field_22902.error("Could not parse WorldTemplate: " + var3.getMessage());
        }

        return var1;
    }
}

