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

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    @Override
    public void click(double d, double e) {
        this.delegate.mouseClicked(d, e);
    }

    @Override
    public void release(double d, double e) {
        this.delegate.mouseReleased(d, e);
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
}

