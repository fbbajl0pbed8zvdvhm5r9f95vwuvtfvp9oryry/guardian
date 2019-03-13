package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class RealmsGuiEventListener {
    public boolean m_10802945(double d, double e, int i) {
        return false;
    }

    public boolean m_73025846(double d, double e, int i) {
        return false;
    }

    public boolean m_00867218(double d, double e, int i, double f, double g) {
        return false;
    }

    public boolean m_71516961(double d, double e, double f) {
        return false;
    }

    public boolean m_56852870(int i, int j, int k) {
        return false;
    }

    public boolean m_25365160(int i, int j, int k) {
        return false;
    }

    public boolean m_19448828(char c, int i) {
        return false;
    }

    public abstract GuiEventListener m_32960168();
}

