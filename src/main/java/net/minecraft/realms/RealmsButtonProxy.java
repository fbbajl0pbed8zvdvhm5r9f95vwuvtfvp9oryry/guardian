package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends ButtonWidget {
    private final RealmsButton delegate;

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, int k, String string) {
        super(i, j, k, string);
        this.delegate = realmsButton;
    }

    public RealmsButtonProxy(RealmsButton realmsButton, int i, int j, int k, String string, int l, int m) {
        super(i, j, k, l, m, string);
        this.delegate = realmsButton;
    }

    public int getId() {
        return super.id;
    }

    public boolean isActive() {
        return super.active;
    }

    public void setActive(boolean bl) {
        super.active = bl;
    }

    public void setMessage(String string) {
        super.message = string;
    }

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    public int getY() {
        return super.y;
    }

    @Override
    public boolean mouseClicked(Minecraft minecraft, int i, int j) {
        if (super.mouseClicked(minecraft, i, j)) {
            this.delegate.mouseClicked(i, j);
        }

        return super.mouseClicked(minecraft, i, j);
    }

    @Override
    public void mouseReleased(int i, int j) {
        this.delegate.mouseReleased(i, j);
    }

    @Override
    public void renderBackground(Minecraft minecraft, int i, int j) {
        this.delegate.renderBackground(i, j);
    }

    public RealmsButton get() {
        return this.delegate;
    }

    @Override
    public int getYImage(boolean bl) {
        return this.delegate.getSuperYImage(bl);
    }

    public int getSuperYImage(boolean bl) {
        return super.getYImage(bl);
    }

    public int getHeight() {
        return this.height;
    }
}

