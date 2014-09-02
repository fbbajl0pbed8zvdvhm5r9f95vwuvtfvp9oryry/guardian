package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DelegatingRealmsButtonWidget;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class RealmsButton {
    protected static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private DelegatingRealmsButtonWidget proxy;

    public RealmsButton(int var1, int var2, int var3, String var4) {
        this.proxy = new DelegatingRealmsButtonWidget(this, var1, var2, var3, var4);
    }

    public RealmsButton(int var1, int var2, int var3, int var4, int var5, String var6) {
        this.proxy = new DelegatingRealmsButtonWidget(this, var1, var2, var3, var6, var4, var5);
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

    public void active(boolean var1) {
        this.proxy.setActive(var1);
    }

    public void msg(String var1) {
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
        this.proxy.render(MinecraftClient.getInstance(), var1, var2);
    }

    public void clicked(int var1, int var2) {
    }

    public void released(int var1, int var2) {
    }

    public void blit(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.proxy.drawTexture(var1, var2, var3, var4, var5, var6);
    }

    public void renderBg(int var1, int var2) {
    }

    public int getYImage(boolean var1) {
        return this.proxy.getDelegateYImage(var1);
    }
}

