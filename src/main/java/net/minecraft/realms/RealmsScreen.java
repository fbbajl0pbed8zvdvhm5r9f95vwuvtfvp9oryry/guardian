package net.minecraft.realms;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public abstract class RealmsScreen extends RealmsGuiEventListener {
    protected Minecraft f_17113912;
    private final RealmsScreenProxy proxy = new RealmsScreenProxy(this);

    public RealmsScreenProxy getWrapped() {
        return this.proxy;
    }

    public void init() {
    }

    public void init(Minecraft minecraft, int i, int j) {
        this.f_17113912 = minecraft;
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        this.proxy.drawCenteredString(string, i, j, k);
    }

    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public void renderBackground() {
        this.proxy.renderBackground();
    }

    public void render(int i, int j, float f) {
        for (int k = 0; k < this.proxy.getButtons().size(); k++) {
            this.proxy.getButtons().get(k).render(i, j, f);
        }
    }

    public void tick() {
    }

    public int getWidth() {
        return this.proxy.width;
    }

    public int getHeight() {
        return this.proxy.height;
    }

    public int getFontHeight() {
        return this.proxy.getFontHeight();
    }

    public List<String> wrapLines(String string, int i) {
        return this.proxy.wrapLines(string, i);
    }

    public void addButton(RealmsButton realmsButton) {
        this.proxy.removeButton(realmsButton);
    }

    public void confirmResult(boolean bl, int i) {
    }

    public static String translate(String string) {
        return I18n.translate(string);
    }

    public void removed() {
    }
}

