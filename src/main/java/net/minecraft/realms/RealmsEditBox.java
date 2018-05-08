package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox extends RealmsGuiEventListener {
    private final TextFieldWidget proxy;

    public RealmsEditBox(int i, int j, int k, int l, int m) {
        this.proxy = new TextFieldWidget(i, Minecraft.getInstance().textRenderer, j, k, l, m);
    }

    public String getText() {
        return this.proxy.getText();
    }

    public void tick() {
        this.proxy.tick();
    }

    public void setText(String string) {
        this.proxy.setText(string);
    }

    @Override
    public boolean m_19448828(char c, int i) {
        return this.proxy.charTyped(c, i);
    }

    @Override
    public GuiEventListener m_87241611() {
        return this.proxy;
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        return this.proxy.keyPressed(i, j, k);
    }

    public boolean isFocused() {
        return this.proxy.isFocused();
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
    public boolean m_02564084(double d) {
        return this.proxy.mouseScrolled(d);
    }

    public void render(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public void setMaxLength(int i) {
        this.proxy.setMaxLength(i);
    }

    public void setEditable(boolean bl) {
        this.proxy.setEditable(bl);
    }
}

