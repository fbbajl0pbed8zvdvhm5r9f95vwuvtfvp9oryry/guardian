package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox {
    private final TextFieldWidget editBox;

    public RealmsEditBox(int i, int j, int k, int l, int m) {
        this.editBox = new TextFieldWidget(i, Minecraft.getInstance().textRenderer, j, k, l, m);
    }

    public String getValue() {
        return this.editBox.getText();
    }

    public void tick() {
        this.editBox.tick();
    }

    public void setFocus(boolean bl) {
        this.editBox.setFocused(bl);
    }

    public void setValue(String string) {
        this.editBox.setText(string);
    }

    public void keyPressed(char c, int i) {
        this.editBox.keyPressed(c, i);
    }

    public boolean isFocused() {
        return this.editBox.isFocused();
    }

    public void mouseClicked(int i, int j, int k) {
        this.editBox.mouseClicked(i, j, k);
    }

    public void render() {
        this.editBox.render();
    }

    public void setMaxLength(int i) {
        this.editBox.setMaxLength(i);
    }

    public void setIsEditable(boolean bl) {
        this.editBox.setEditable(bl);
    }
}

