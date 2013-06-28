package net.minecraft.client;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1624 extends class_1519 {
    public List field_6388 = Lists.newArrayList();

    public static class_1624 method_5702(String var0) {
        class_1624 var1 = new class_1624();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("invites")) {
                for (JsonNode var4 : var2.getArrayNode("invites")) {
                    var1.field_6388.add(class_1623.method_5701(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        }

        return var1;
    }
}

