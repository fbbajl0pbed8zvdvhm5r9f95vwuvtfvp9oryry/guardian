package net.minecraft.client;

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
            class_311 var2 = new class_276().method_688(var0);
            if (var2.method_4922("servers")) {
                for (class_287 var4 : var2.method_706("servers")) {
                    var1.field_5922.add(class_1513.method_5113(var4));
                }
            }
        } catch (class_315 var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

