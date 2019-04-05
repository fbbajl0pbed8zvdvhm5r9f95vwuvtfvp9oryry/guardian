package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class AbstractRealmsButton<P extends ButtonWidget & RealmsAbstractButtonProxy<?>> {
    public abstract P m_56503723();

    public boolean m_65274438() {
        return this.m_56503723().m_35809149();
    }

    public void m_77707615(boolean bl) {
        this.m_56503723().m_74182679(bl);
    }

    public boolean m_72731784() {
        return this.m_56503723().m_27545598();
    }

    public void m_55092175(boolean bl) {
        this.m_56503723().m_03063377(bl);
    }

    public void m_24171260(int i, int j, float f) {
        this.m_56503723().render(i, j, f);
    }

    public void m_84009697(int i, int j, int k, int l, int m, int n) {
        this.m_56503723().drawTexture(i, j, k, l, m, n);
    }

    public void m_87132460() {
    }
}

