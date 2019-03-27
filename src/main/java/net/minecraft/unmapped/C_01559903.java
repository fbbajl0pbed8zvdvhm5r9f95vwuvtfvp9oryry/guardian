package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_01559903 extends C_18392283 {
    protected final C_01559903.C_55920227 f_19589033;

    public C_01559903(int i, int j, int k, int l, String string, C_01559903.C_55920227 c_55920227) {
        super(i, j, k, l, string);
        this.f_19589033 = c_55920227;
    }

    @Override
    public void m_83430595() {
        this.f_19589033.m_47938761(this);
    }

    @Environment(EnvType.CLIENT)
    public interface C_55920227 {
        void m_47938761(C_01559903 c_01559903);
    }
}

