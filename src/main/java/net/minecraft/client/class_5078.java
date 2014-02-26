package net.minecraft.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5079;
import net.minecraft.class_5086;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5078 extends class_5080 {
    private static final Logger field_22894 = LogManager.getLogger();
    public long field_22891;
    public int field_22892;
    public class_5079 field_22893 = class_5079.NORMAL;

    public static class_5078 method_22342(String var0) {
        class_5078 var1 = new class_5078();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.field_22891 = class_5086.method_22349("startDate", var3, 0L);
            var1.field_22892 = class_5086.method_22348("daysLeft", var3, 0);
            var1.field_22893 = method_22343(class_5086.method_22350("subscriptionType", var3, class_5079.NORMAL.name()));
        } catch (Exception var4) {
            field_22894.error("Could not parse Subscription: " + var4.getMessage());
        }

        return var1;
    }

    private static class_5079 method_22343(String var0) {
        try {
            return class_5079.valueOf(var0);
        } catch (Exception var2) {
            return class_5079.NORMAL;
        }
    }
}

