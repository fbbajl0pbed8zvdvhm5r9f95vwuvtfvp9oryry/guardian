package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.realms.RealmsGuiEventListener;

@Environment(EnvType.CLIENT)
public class C_30610634 implements GuiEventListener {
    private final RealmsGuiEventListener f_91348245;

    public C_30610634(RealmsGuiEventListener realmsGuiEventListener) {
        this.f_91348245 = realmsGuiEventListener;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_91348245.m_10802945(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_91348245.m_73025846(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_91348245.m_00867218(d, e, i, f, g);
    }

    @Override
    public boolean mouseScrolled(double d) {
        return this.f_91348245.m_02564084(d);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.f_91348245.m_56852870(i, j, k);
    }

    @Override
    public boolean keyReleased(int i, int j, int k) {
        return this.f_91348245.m_74442988(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.f_91348245.m_19448828(c, i);
    }
}

