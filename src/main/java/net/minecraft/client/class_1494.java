package net.minecraft.client;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_1494 implements Comparator {
    private final String field_5830;

    private class_1494(class_1618 var1, String var2) {
        this.field_5829 = var1;
        this.field_5830 = var2;
    }

    public int compare(class_1513 var1, class_1513 var2) {
        if (var1.field_5908.equals(var2.field_5908)) {
            if (var1.field_5904 < var2.field_5904) {
                return 1;
            } else {
                return var1.field_5904 > var2.field_5904 ? -1 : 0;
            }
        } else {
            if (var1.field_5908.equals(this.field_5830)) {
                return -1;
            }

            if (var2.field_5908.equals(this.field_5830)) {
                return 1;
            }

            if (var1.field_5907.equals("CLOSED") || var2.field_5907.equals("CLOSED")) {
                if (var1.field_5907.equals("CLOSED")) {
                    return 1;
                }

                if (var2.field_5907.equals("CLOSED")) {
                    return 0;
                }
            }

            if (var1.field_5904 < var2.field_5904) {
                return 1;
            } else {
                return var1.field_5904 > var2.field_5904 ? -1 : 0;
            }
        }
    }
}

