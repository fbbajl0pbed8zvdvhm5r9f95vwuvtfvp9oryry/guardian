package net.minecraft.client;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5074 extends class_5080 {
    public String field_22879;
    public String field_22880;
    public String field_22881;

    public static class_5074 method_22332(JsonObject var0) {
        class_5074 var1 = new class_5074();

        try {
            var1.field_22879 = var0.get("invitationId").getAsString();
            var1.field_22880 = var0.get("worldName").getAsString();
            var1.field_22881 = var0.get("worldOwnerName").getAsString();
        } catch (Exception var3) {
        }

        return var1;
    }
}

