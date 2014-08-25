package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox {
    private final TextFieldWidget proxy;

    public RealmsEditBox(int var1, int var2, int var3, int var4, int var5) {
        this.proxy = new TextFieldWidget(var1, Minecraft.getInstance().textRenderer, var2, var3, var4, var5);
    }

    public String getText() {
        return this.proxy.getText();
    }

    public void tick() {
        this.proxy.tick();
    }

    public void setFocused(boolean var1) {
        this.proxy.setFocused(var1);
    }

    public void setText(String var1) {
        this.proxy.setText(var1);
    }

    public void keyPressed(char var1, int var2) {
        this.proxy.keyPressed(var1, var2);
    }

    public boolean isFocused() {
        return this.proxy.isFocused();
    }

    public void mouseClicked(int var1, int var2, int var3) {
        this.proxy.mouseClicked(var1, var2, var3);
    }

    public void render() {
        this.proxy.render();
    }

    public void setMaxLength(int var1) {
        this.proxy.setMaxLength(var1);
    }

    public void setEditable(boolean var1) {
        this.proxy.setEditable(var1);
    }
}

