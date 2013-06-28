package net.minecraft.client;

import argo.jdom.JdomParser;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1514 extends class_1519 {
    public String field_5921;

    public static class_1514 method_5120(String var0) {
        class_1514 var1 = new class_1514();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            var1.field_5921 = var2.getStringValue("address");
        } catch (InvalidSyntaxException var3) {
        } catch (IllegalArgumentException var4) {
        }

        return var1;
    }
}

