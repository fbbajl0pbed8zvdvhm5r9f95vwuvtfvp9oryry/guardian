package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.TextFieldWidget;

@Environment(EnvType.CLIENT)
public class RealmsEditBox {
    private final TextFieldWidget editBox;

    public RealmsEditBox(int var1, int var2, int var3, int var4, int var5) {
        this.editBox = new TextFieldWidget(var1, MinecraftClient.getInstance().textRenderer, var2, var3, var4, var5);
    }

    public String getValue() {
        return this.editBox.getText();
    }

    public void tick() {
        this.editBox.tick();
    }

    public void setFocus(boolean var1) {
        this.editBox.setFocused(var1);
    }

    public void setValue(String var1) {
        this.editBox.setText(var1);
    }

    public void keyPressed(char var1, int var2) {
        this.editBox.keyPressed(var1, var2);
    }

    public boolean isFocused() {
        return this.editBox.isFocused();
    }

    public void mouseClicked(int var1, int var2, int var3) {
        this.editBox.mouseClicked(var1, var2, var3);
    }

    public void render() {
        this.editBox.render();
    }

    public void setMaxLength(int var1) {
        this.editBox.setMaxLength(var1);
    }

    public void setIsEditable(boolean var1) {
        this.editBox.setEditable(var1);
    }
}

