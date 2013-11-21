package net.minecraft.client;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_5069 implements Comparator {
    private final String field_22868;

    private class_5069(class_5039 var1, String var2) {
        this.field_22956 = var1;
        this.field_22868 = var2;
    }

    public int compare(class_5067 var1, class_5067 var2) {
        if (var1.field_22855.equals(var2.field_22855)) {
            if (var1.field_22850 < var2.field_22850) {
                return 1;
            } else {
                return var1.field_22850 > var2.field_22850 ? -1 : 0;
            }
        } else {
            if (var1.field_22855.equals(this.field_22868)) {
                return -1;
            }

            if (var2.field_22855.equals(this.field_22868)) {
                return 1;
            }

            if (var1.field_22854.equals("CLOSED") || var2.field_22854.equals("CLOSED")) {
                if (var1.field_22854.equals("CLOSED")) {
                    return 1;
                }

                if (var2.field_22854.equals("CLOSED")) {
                    return 0;
                }
            }

            if (var1.field_22850 < var2.field_22850) {
                return 1;
            } else {
                return var1.field_22850 > var2.field_22850 ? -1 : 0;
            }
        }
    }
}

