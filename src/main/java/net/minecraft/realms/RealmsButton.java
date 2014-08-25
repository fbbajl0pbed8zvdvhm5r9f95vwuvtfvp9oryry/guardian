package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class RealmsButton {
    protected static final Identifier TEXTURE_LOCATION = new Identifier("textures/gui/widgets.png");
    private RealmsButtonProxy proxy;

    public RealmsButton(int var1, int var2, int var3, String var4) {
        this.proxy = new RealmsButtonProxy(this, var1, var2, var3, var4);
    }

    public RealmsButton(int var1, int var2, int var3, int var4, int var5, String var6) {
        this.proxy = new RealmsButtonProxy(this, var1, var2, var3, var6, var4, var5);
    }

    public ButtonWidget getProxy() {
        return this.proxy;
    }

    public int getId() {
        return this.proxy.getId();
    }

    public boolean isActive() {
        return this.proxy.isActive();
    }

    public void setActive(boolean var1) {
        this.proxy.setActive(var1);
    }

    public void setMessage(String var1) {
        this.proxy.setMessage(var1);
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

    public void render(int var1, int var2) {
        this.proxy.render(Minecraft.getInstance(), var1, var2);
    }

    public void mouseClicked(int var1, int var2) {
    }

    public void mouseReleased(int var1, int var2) {
    }

    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.proxy.drawTexture(var1, var2, var3, var4, var5, var6);
    }

    public void renderBackground(int var1, int var2) {
    }

    public int getSuperYImage(boolean var1) {
        return this.proxy.getSuperYImage(var1);
    }
}

