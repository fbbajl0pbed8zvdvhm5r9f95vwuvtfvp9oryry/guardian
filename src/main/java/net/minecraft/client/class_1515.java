package net.minecraft.client;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1515 extends class_1519 {
    public List field_5922;

    public static class_1515 method_5121(String var0) {
        class_1515 var1 = new class_1515();
        var1.field_5922 = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("servers")) {
                for (JsonNode var4 : var2.getArrayNode("servers")) {
                    var1.field_5922.add(class_1513.method_5700(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

