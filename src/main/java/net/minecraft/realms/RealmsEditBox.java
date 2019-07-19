package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;

@Environment(EnvType.CLIENT)
public class RealmsEditBox extends RealmsGuiEventListener {
    private final EditBox editBox;

    public RealmsEditBox(int i, int j, int k, int l, int m, String string) {
        this.editBox = new EditBox(Minecraft.getInstance().font, j, k, l, m, (EditBox)null, string);
    }

    public String getValue() {
        return this.editBox.getValue();
    }

    public void tick() {
        this.editBox.tick();
    }

    public void setValue(String string) {
        this.editBox.setValue(string);
    }

    public boolean charTyped(char c, int i) {
        return this.editBox.charTyped(c, i);
    }

    public GuiEventListener getProxy() {
        return this.editBox;
    }

    public boolean keyPressed(int i, int j, int k) {
        return this.editBox.keyPressed(i, j, k);
    }

    public boolean isFocused() {
        return this.editBox.isFocused();
    }

    public boolean mouseClicked(double d, double e, int i) {
        return this.editBox.mouseClicked(d, e, i);
    }

    public boolean mouseReleased(double d, double e, int i) {
        return this.editBox.mouseReleased(d, e, i);
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.editBox.mouseDragged(d, e, i, f, g);
    }

    public boolean mouseScrolled(double d, double e, double f) {
        return this.editBox.mouseScrolled(d, e, f);
    }

    public void render(int i, int j, float f) {
        this.editBox.render(i, j, f);
    }

    public void setMaxLength(int i) {
        this.editBox.setMaxLength(i);
    }

    public void setIsEditable(boolean bl) {
        this.editBox.setEditable(bl);
    }
}

