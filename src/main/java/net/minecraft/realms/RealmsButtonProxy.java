package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_0818095;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends C_0818095 implements RealmsAbstractButtonProxy<RealmsButton> {
    private final RealmsButton button;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string) {
        super(i, j, string);
        this.button = realmsButton;
    }

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, String string, int k, int l) {
        super(i, j, k, l, string);
        this.button = realmsButton;
    }

    @Override
    public boolean active() {
        return this.active;
    }

    @Override
    public void active(boolean bl) {
        this.active = bl;
    }

    @Override
    public boolean isVisible() {
        return this.visible;
    }

    @Override
    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    @Override
    public void setMessage(String string) {
        super.setMessage(string);
    }

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    public int m_6917855() {
        return this.y;
    }

    @Override
    public void onPress() {
        this.button.onPress();
    }

    @Override
    public void onRelease(double d, double e) {
        this.button.onRelease(d, e);
    }

    @Override
    public void renderBg(Minecraft minecraft, int i, int j) {
        this.button.renderBg(i, j);
    }

    public RealmsButton getButton() {
        return this.button;
    }

    @Override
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

