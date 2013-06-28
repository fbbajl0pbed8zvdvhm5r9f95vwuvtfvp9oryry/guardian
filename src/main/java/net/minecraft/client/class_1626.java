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
public class class_1626 extends class_1519 {
    public List field_6394;

    public static class_1626 method_5704(String var0) {
        class_1626 var1 = new class_1626();
        var1.field_6394 = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("templates")) {
                for (JsonNode var4 : var2.getArrayNode("templates")) {
                    var1.field_6394.add(class_1625.method_5703(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

