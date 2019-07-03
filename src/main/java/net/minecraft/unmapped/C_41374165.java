package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class C_41374165 implements Runnable {
    protected C_27571446 f_86426765;

    public void m_91013629(C_27571446 c_27571446) {
        this.f_86426765 = c_27571446;
    }

    public void m_97077230(String string) {
        this.f_86426765.m_40195377(string);
    }

    public void m_89745804(String string) {
        this.f_86426765.m_34606368(string);
    }

    public boolean m_98273011() {
        return this.f_86426765.m_48198621();
    }

    public void m_29478033() {
    }

    public void m_91766082() {
    }

    public void m_57646434() {
    }
}

