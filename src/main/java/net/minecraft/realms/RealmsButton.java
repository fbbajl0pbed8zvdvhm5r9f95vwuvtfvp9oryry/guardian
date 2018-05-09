package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class RealmsButton {
    protected static final Identifier TEXTURE_LOCATION = new Identifier("textures/gui/widgets.png");
    private final RealmsButtonProxy proxy;

    public RealmsButton(int i, int j, int k, String string) {
        this.proxy = new RealmsButtonProxy(this, i, j, k, string) {
            @Override
            public void click(double d, double e) {
                RealmsButton.this.mouseClicked(d, e);
            }
        };
    }

    public ButtonWidget getProxy() {
        return this.proxy;
    }

    public void render(int i, int j, float f) {
        this.proxy.render(i, j, f);
    }

    public void renderBackground(int i, int j) {
    }

    public int getSuperYImage(boolean bl) {
        return this.proxy.getSuperYImage(bl);
    }

    public abstract void mouseClicked(double d, double e);

    public void mouseReleased(double d, double e) {
    }
}

