package net.minecraft.util.crash;

import java.util.Comparator;

class CrashReport__23591129__60625592 implements Comparator<Class> {
    CrashReport__23591129__60625592(CrashReport__23591129 var1) {
        this.f_19559108 = var1;
    }

    public int compare(Class var1, Class var2) {
        String var3 = var1.getPackage() == null ? "" : var1.getPackage().getName();
        String var4 = var2.getPackage() == null ? "" : var2.getPackage().getName();
        return var3.compareTo(var4);
    }
}

