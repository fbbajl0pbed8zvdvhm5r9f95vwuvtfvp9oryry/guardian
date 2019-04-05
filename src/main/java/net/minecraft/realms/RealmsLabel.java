package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public class RealmsLabel extends RealmsGuiEventListener {
    private final RealmsLabelProxy proxy = new RealmsLabelProxy(this);
    private final String text;
    private final int f_0668945;
    private final int f_8276938;
    private final int color;

    public RealmsLabel(String string, int i, int j, int k) {
        this.text = string;
        this.f_0668945 = i;
        this.f_8276938 = j;
        this.color = k;
    }

    public void render(RealmsScreen realmsScreen) {
        realmsScreen.drawCenteredString(this.text, this.f_0668945, this.f_8276938, this.color);
    }

    @Override
    public GuiEventListener getProxy() {
        return this.proxy;
    }

    public String getText() {
        return this.text;
    }
}

