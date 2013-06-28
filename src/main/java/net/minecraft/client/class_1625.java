package net.minecraft.client;

import argo.jdom.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1625 extends class_1519 {
    public String field_6390;
    public String field_6391;
    public String field_6392;
    public String field_6393;

    public static class_1625 method_5703(JsonNode var0) {
        class_1625 var1 = new class_1625();

        try {
            var1.field_6390 = var0.getNumberValue("id");
            var1.field_6391 = var0.getStringValue("name");
            var1.field_6392 = var0.getStringValue("version");
            var1.field_6393 = var0.getStringValue("author");
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

