package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class C_0169072 implements Runnable {
    protected C_9684604 f_1412023;

    public void m_3238027(C_9684604 c_9684604) {
        this.f_1412023 = c_9684604;
    }

    public void m_5055569(String string) {
        this.f_1412023.m_5743995(string);
    }

    public void m_5873813(String string) {
        this.f_1412023.m_4664103(string);
    }

    public boolean m_4317854() {
        return this.f_1412023.m_4150324();
    }

    public void m_1728608() {
    }

    public void m_2763835() {
    }

    public void m_8880024() {
    }
}

