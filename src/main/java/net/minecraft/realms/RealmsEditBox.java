package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox extends RealmsGuiEventListener {
    private final TextFieldWidget proxy;

    public RealmsEditBox(int i, int j, int k, int l, int m, String string) {
        this.proxy = new TextFieldWidget(Minecraft.getInstance().textRenderer, j, k, l, m, null, string);
    }

    public String m_22283783() {
        return this.proxy.getText();
    }

    public void m_17235357() {
        this.proxy.tick();
    }

    public void m_37067744(String string) {
        this.proxy.setText(string);
    }

    @Override
    public boolean m_19448828(char c, int i) {
        return this.proxy.charTyped(c, i);
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.proxy;
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        return this.proxy.keyPressed(i, j, k);
    }

    public boolean m_24699723() {
        return this.proxy.m_17837825();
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

    @Override
    public boolean m_71516961(double d, double e, double f) {
        return this.proxy.mouseScrolled(d, e, f);
    }

    public void m_87648692(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public void m_70711619(int i) {
        this.proxy.setMaxLength(i);
    }

    public void m_74422501(boolean bl) {
        this.proxy.setEditable(bl);
    }
}

