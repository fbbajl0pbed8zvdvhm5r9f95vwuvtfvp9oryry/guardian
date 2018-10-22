package net.minecraft.world.biome.layer;

import net.minecraft.class_4036;
import net.minecraft.class_4040;
import net.minecraft.class_4046;
import net.minecraft.class_4051;

public enum class_74 implements class_4051 {
    INSTANCE;

    @Override
    public int method_17880(class_4040 lvt1, class_4036 lvt2, int i, int j) {
        if (i == -lvt2.method_17838()
            && j == -lvt2.method_17839()
            && lvt2.method_17838() > -lvt2.method_17840()
            && lvt2.method_17838() <= 0
            && lvt2.method_17839() > -lvt2.method_17841()
            && lvt2.method_17839() <= 0) {
            return 1;
        } else {
            return lvt1.method_17850(10) == 0 ? 1 : class_4046.field_19609;
        }
    }
}

