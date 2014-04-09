package net.minecraft;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class class_5068 implements Comparator {
    public int compare(class_5076 var1, class_5076 var2) {
        return var1.method_22334().toLowerCase().compareTo(var2.method_22334().toLowerCase());
    }
}

