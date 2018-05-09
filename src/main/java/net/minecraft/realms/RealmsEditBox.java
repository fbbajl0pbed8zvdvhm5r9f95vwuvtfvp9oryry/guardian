package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox extends RealmsGuiEventListener {
    private final TextFieldWidget proxy;

    @Override
    public boolean m_19448828(char c, int i) {
        return this.proxy.charTyped(c, i);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        return this.proxy.keyPressed(i, j, k);
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        return this.proxy.mouseClicked(d, e, i);
    }

    @Override
    public boolean m_73025846(double d, double e, int i) {
        return this.proxy.mouseReleased(d, e, i);
    }

    @Override
    public boolean m_00867218(double d, double e, int i, double f, double g) {
        return this.proxy.mouseDragged(d, e, i, f, g);
    }
}

