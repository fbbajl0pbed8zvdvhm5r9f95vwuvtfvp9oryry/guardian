package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.realms.RealmsButton;

@Environment(EnvType.CLIENT)
public class DelegatingRealmsButtonWidget extends ButtonWidget {
    private RealmsButton realmsButton;

    public DelegatingRealmsButtonWidget(RealmsButton var1, int var2, int var3, int var4, String var5) {
        super(var2, var3, var4, var5);
        this.realmsButton = var1;
    }

    public DelegatingRealmsButtonWidget(RealmsButton var1, int var2, int var3, int var4, String var5, int var6, int var7) {
        super(var2, var3, var4, var6, var7, var5);
        this.realmsButton = var1;
    }

    public int getId() {
        return super.id;
    }

    public boolean isActive() {
        return super.active;
    }

    public void setActive(boolean var1) {
        super.active = var1;
    }

    public void setMessage(String var1) {
        super.message = var1;
    }

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    public int getY() {
        return super.y;
    }

    @Override
    public boolean isMouseOver(MinecraftClient var1, int var2, int var3) {
        if (super.isMouseOver(var1, var2, var3)) {
            this.realmsButton.clicked(var2, var3);
        }

        return super.isMouseOver(var1, var2, var3);
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        this.realmsButton.released(var1, var2);
    }

    @Override
    public void mouseDragged(MinecraftClient var1, int var2, int var3) {
        this.realmsButton.renderBg(var2, var3);
    }

    public RealmsButton getDelegate() {
        return this.realmsButton;
    }

    @Override
    public int getYImage(boolean var1) {
        return this.realmsButton.getYImage(var1);
    }

    public int getDelegateYImage(boolean var1) {
        return super.getYImage(var1);
    }

    public int getHeight() {
        return this.height;
    }
}

