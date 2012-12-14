package net.minecraft.util.crash;

import java.util.Comparator;
import net.minecraft.util.crash.provider.SuspiciousClassesProvider;

class class_1390 implements Comparator {
    class_1390(SuspiciousClassesProvider var1) {
        this.field_5305 = var1;
    }

    public int compare(Class var1, Class var2) {
        String var3 = var1.getPackage() == null ? "" : var1.getPackage().getName();
        String var4 = var2.getPackage() == null ? "" : var2.getPackage().getName();
        return var3.compareTo(var4);
    }
}

