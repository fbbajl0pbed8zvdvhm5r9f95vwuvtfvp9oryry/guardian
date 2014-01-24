package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class C_64187860__C_81639190__56325229 extends ThreadGroup {
    C_64187860__C_81639190__56325229(C_64187860__C_81639190 var1, String var2) {
        super(var2);
        this.f_50762758 = var1;
    }

    @Override
    public void uncaughtException(Thread var1, Throwable var2) {
        C_64187860__C_81639190.m_23343711().error("Uncaught in thread {}: {}", var1.getName(), var2);
    }
}

