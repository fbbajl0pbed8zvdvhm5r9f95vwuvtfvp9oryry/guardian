package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class RealmsButton {
    protected static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private final RealmsButtonProxy proxy;

    public RealmsButton(int i, int j, int k, String string) {
        this.proxy = new RealmsButtonProxy(this, i, j, k, string);
    }

    public RealmsButton(int i, int j, int k, int l, int m, String string) {
        this.proxy = new RealmsButtonProxy(this, i, j, k, string, l, m);
    }

    public ButtonWidget getProxy() {
        return this.proxy;
    }

    public int getId() {
        return this.proxy.getId();
    }

    public boolean active() {
        return this.proxy.isActive();
    }

    public void active(boolean bl) {
        this.proxy.setActive(bl);
    }

    public void msg(String string) {
        this.proxy.setMessage(string);
    }

    public int getWidth() {
        return this.proxy.getWidth();
    }

    public int getHeight() {
        return this.proxy.getHeight();
    }

    public int getY() {
        return this.proxy.getY();
    }

    public void render(int i, int j, float f) {
        this.proxy.render(Minecraft.getInstance(), i, j, f);
    }

    public void clicked(int i, int j) {
    }

    public void released(int i, int j) {
    }

    public void blit(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public void renderBg(int i, int j) {
    }

    public int getYImage(boolean bl) {
        return this.proxy.getSuperYImage(bl);
    }
}

