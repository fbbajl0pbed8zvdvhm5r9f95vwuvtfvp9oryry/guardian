package net.minecraft.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5065 extends class_5080 {
    public String field_22842;
    public Date field_22843;
    public long field_22844;

    public static class_5065 method_22313(JsonElement var0) {
        JsonObject var1 = var0.getAsJsonObject();
        class_5065 var2 = new class_5065();

        try {
            var2.field_22842 = var1.get("backupId").getAsString();
            var2.field_22843 = new Date(Long.parseLong(var1.get("lastModifiedDate").getAsString()));
            var2.field_22844 = Long.parseLong(var1.get("size").getAsString());
        } catch (IllegalArgumentException var4) {
        }

        return var2;
    }
}

