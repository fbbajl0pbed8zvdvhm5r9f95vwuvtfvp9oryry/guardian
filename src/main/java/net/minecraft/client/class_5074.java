package net.minecraft.client;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5086;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5074 extends class_5080 {
    private static final Logger field_22882 = LogManager.getLogger();
    public String field_22879;
    public String field_22880;
    public String field_22881;

    public static class_5074 method_22332(JsonObject var0) {
        class_5074 var1 = new class_5074();

        try {
            var1.field_22879 = class_5086.method_22350("invitationId", var0, "");
            var1.field_22880 = class_5086.method_22350("worldName", var0, "");
            var1.field_22881 = class_5086.method_22350("worldOwnerName", var0, "");
        } catch (Exception var3) {
            field_22882.error("Could not parse PendingInvite: " + var3.getMessage());
        }

        return var1;
    }
}

