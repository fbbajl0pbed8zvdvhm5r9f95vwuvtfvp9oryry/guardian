package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;

@Environment(EnvType.CLIENT)
public class RealmsSliderButtonProxy extends AbstractSliderButton implements RealmsAbstractButtonProxy<RealmsSliderButton> {
    private final RealmsSliderButton button;

    public RealmsSliderButtonProxy(RealmsSliderButton realmsSliderButton, int i, int j, int k, int l, double d) {
        super(i, j, k, l, d);
        this.button = realmsSliderButton;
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
        this.button.onClick(d, e);
    }

    public void onRelease(double d, double e) {
        this.button.onRelease(d, e);
    }

    public void updateMessage() {
        this.button.updateMessage();
    }

    public void applyValue() {
        this.button.applyValue();
    }

    public double getValue() {
        return this.value;
    }

    public void setValue(double d) {
        this.value = d;
    }

    public void renderBg(Minecraft minecraft, int i, int j) {
        super.renderBg(minecraft, i, j);
    }

    public RealmsSliderButton getButton() {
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
}

