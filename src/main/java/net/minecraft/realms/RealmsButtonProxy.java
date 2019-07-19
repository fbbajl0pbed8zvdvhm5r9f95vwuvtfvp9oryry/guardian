package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends Button implements RealmsAbstractButtonProxy<RealmsButton> {
    private final RealmsButton button;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string, int k, int l, Button.OnPress onPress) {
        super(i, j, k, l, string, onPress);
        this.button = realmsButton;
    }

    public boolean active() {
        return this.active;
    }

    public void active(boolean bl) {
        this.active = bl;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    public void setMessage(String string) {
        super.setMessage(string);
    }

    public int getWidth() {
        return super.getWidth();
    }

    public int y() {
        return this.y;
    }

    public void onClick(double d, double e) {
        this.button.onPress();
    }

    public void onRelease(double d, double e) {
        this.button.onRelease(d, e);
    }

    public void renderBg(Minecraft minecraft, int i, int j) {
        this.button.renderBg(i, j);
    }

    public void renderButton(int i, int j, float f) {
        this.button.renderButton(i, j, f);
    }

    public void superRenderButton(int i, int j, float f) {
        super.renderButton(i, j, f);
    }

    public RealmsButton getButton() {
        return this.button;
    }

    public int getYImage(boolean bl) {
        return this.button.getYImage(bl);
    }

    public int getSuperYImage(boolean bl) {
        return super.getYImage(bl);
    }

    public int getHeight() {
        return this.height;
    }

    public boolean isHovered() {
        return super.isHovered();
    }
}

