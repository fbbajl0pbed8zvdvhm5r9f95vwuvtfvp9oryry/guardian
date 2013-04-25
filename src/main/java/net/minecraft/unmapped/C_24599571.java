package net.minecraft.unmapped;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_24599571 {
    private List f_54496148;
    private int f_07887519 = -1;
    private boolean f_05186928 = false;

    public C_24599571() {
        this.f_54496148 = new ArrayList();
    }

    public void m_24035931(int var1) {
        this.f_07887519 = var1;
    }

    public int m_93843356() {
        return this.f_07887519;
    }

    public void m_51058283(boolean var1) {
        this.f_05186928 = var1;
    }

    public boolean m_61566169() {
        return this.f_05186928;
    }
}

