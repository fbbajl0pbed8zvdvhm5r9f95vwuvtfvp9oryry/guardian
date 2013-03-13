package net.minecraft.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_4529 {
    public List field_22356;
    public class_4528 field_22357;

    public static class_4529 method_21791(String var0) {
        class_4529 var1 = new class_4529();
        var1.field_22356 = new ArrayList();

        try {
            class_311 var2 = new class_276().method_688(var0);
            if (var2.method_4922("locations")) {
                for (class_287 var4 : var2.method_706("locations")) {
                    var1.field_22356.add(class_4528.method_21789(var4));
                }
            }

            var1.field_22357 = class_4528.method_21790(var2, "suggestion");
        } catch (class_315 var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

