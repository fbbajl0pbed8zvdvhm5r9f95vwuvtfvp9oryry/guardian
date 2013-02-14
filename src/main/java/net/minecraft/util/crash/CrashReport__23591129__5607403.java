package net.minecraft.util.crash;

import java.util.Comparator;

class CrashReport__23591129__5607403 implements Comparator<Class> {
    CrashReport__23591129__5607403(CrashReport__3210066 var1) {
        this.f_8507087 = var1;
    }

    public int compare(Class var1, Class var2) {
        String var3 = var1.getPackage() == null ? "" : var1.getPackage().getName();
        String var4 = var2.getPackage() == null ? "" : var2.getPackage().getName();
        return var3.compareTo(var4);
    }
}

