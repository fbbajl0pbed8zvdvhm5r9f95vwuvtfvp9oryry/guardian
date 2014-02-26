package net.minecraft.client;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5069 implements Comparator {
    private final String field_22868;

    public class_5069(String var1) {
        this.field_22868 = var1;
    }

    public int compare(class_5067 var1, class_5067 var2) {
        if (var1.field_22855.equals(var2.field_22855)) {
            if (var1.field_22854 == class_5070.UNINITIALIZED) {
                return -1;
            } else {
                return var2.field_22854 == class_5070.UNINITIALIZED ? 1 : (int)(var2.field_22850 - var1.field_22850);
            }
        } else {
            if (var1.field_22855.equals(this.field_22868)) {
                return -1;
            }

            if (var2.field_22855.equals(this.field_22868)) {
                return 1;
            }

            if (var1.field_22854 != class_5070.CLOSED && var2.field_22854 != class_5070.CLOSED) {
                if (var1.field_22850 < var2.field_22850) {
                    return 1;
                } else {
                    return var1.field_22850 > var2.field_22850 ? -1 : 0;
                }
            } else {
                return var1.field_22854 == class_5070.CLOSED ? 1 : 0;
            }
        }
    }
}

