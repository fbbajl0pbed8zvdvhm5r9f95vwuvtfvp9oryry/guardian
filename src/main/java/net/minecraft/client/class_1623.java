package net.minecraft.client;

import argo.jdom.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1623 extends class_1519 {
    public String field_6385;
    public String field_6386;
    public String field_6387;

    public static class_1623 method_5701(JsonNode var0) {
        class_1623 var1 = new class_1623();

        try {
            var1.field_6385 = var0.getStringValue("invitationId");
            var1.field_6386 = var0.getStringValue("worldName");
            var1.field_6387 = var0.getStringValue("worldOwnerName");
        } catch (Exception var3) {
        }

        return var1;
    }
}

