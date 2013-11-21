package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class C_2955379 extends ThreadGroup {
    C_2955379(C_8843576 var1, String var2) {
        super(var2);
        this.f_7694366 = var1;
    }

    @Override
    public void uncaughtException(Thread var1, Throwable var2) {
        C_8843576.m_6643939().error("Uncaught in thread {}: {}", var1.getName(), var2);
    }
}

