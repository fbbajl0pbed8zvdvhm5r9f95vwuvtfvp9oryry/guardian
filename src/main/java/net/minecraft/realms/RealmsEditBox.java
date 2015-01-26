package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox {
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

    public void setFocused(boolean bl) {
        this.proxy.setFocused(bl);
    }

    public void setText(String string) {
        this.proxy.setText(string);
    }

    public void keyPressed(char c, int i) {
        this.proxy.keyPressed(c, i);
    }

    public boolean isFocused() {
        return this.proxy.isFocused();
    }

    public void mouseClicked(int i, int j, int k) {
        this.proxy.mouseClicked(i, j, k);
    }

    public void render() {
        this.proxy.render();
    }

    public void setMaxLength(int i) {
        this.proxy.setMaxLength(i);
    }

    public void setEditable(boolean bl) {
        this.proxy.setEditable(bl);
    }
}

