package net.minecraft.unmapped;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_5794480 {
    private List f_7676318;
    private int f_3121661 = -1;
    private boolean f_4589547 = false;

    public C_5794480() {
        this.f_7676318 = new ArrayList();
    }

    public void m_4906873(int var1) {
        this.f_3121661 = var1;
    }

    public int m_3110584() {
        return this.f_3121661;
    }

    public void m_3306761(boolean var1) {
        this.f_4589547 = var1;
    }

    public boolean m_8272565() {
        return this.f_4589547;
    }
}

