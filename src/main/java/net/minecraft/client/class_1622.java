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
public class class_1622 {
    public List field_6382;

    public static class_1622 method_5699(String var0) {
        class_1622 var1 = new class_1622();
        var1.field_6382 = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("backups")) {
                for (JsonNode var4 : var2.getArrayNode("backups")) {
                    var1.field_6382.add(class_1621.method_5698(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

