package net.minecraft.util.profiler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class class_840 implements Comparable {
    public double field_3095;
    public double field_3096;
    public String field_3097;

    public class_840(String var1, double var2, double var4) {
        this.field_3097 = var1;
        this.field_3095 = var2;
        this.field_3096 = var4;
    }

    public int compareTo(class_840 var1) {
        if (var1.field_3095 < this.field_3095) {
            return -1;
        } else {
            return var1.field_3095 > this.field_3095 ? 1 : var1.field_3097.compareTo(this.field_3097);
        }
    }

    @Environment(EnvType.CLIENT)
    public int method_2361() {
        return (this.field_3097.hashCode() & 11184810) + 4473924;
    }
}

