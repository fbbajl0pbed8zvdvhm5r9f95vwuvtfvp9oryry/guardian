package net.minecraft.client;

import argo.jdom.JdomParser;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1518 extends class_1519 {
    public long field_5926;
    public int field_5927;

    public static class_1518 method_5122(String var0) {
        class_1518 var1 = new class_1518();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            var1.field_5926 = Long.parseLong(var2.getNumberValue("startDate"));
            var1.field_5927 = Integer.parseInt(var2.getNumberValue("daysLeft"));
        } catch (InvalidSyntaxException var3) {
        } catch (IllegalArgumentException var4) {
        }

        return var1;
    }
}

