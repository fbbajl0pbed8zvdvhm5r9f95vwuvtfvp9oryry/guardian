package net.minecraft.client;

import argo.jdom.JsonNode;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1621 extends class_1519 {
    public String field_6379;
    public Date field_6380;
    public long field_6381;

    public static class_1621 method_5698(JsonNode var0) {
        class_1621 var1 = new class_1621();

        try {
            var1.field_6379 = var0.getStringValue("backupId");
            var1.field_6380 = new Date(Long.parseLong(var0.getNumberValue("lastModifiedDate")));
            var1.field_6381 = Long.parseLong(var0.getNumberValue("size"));
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

