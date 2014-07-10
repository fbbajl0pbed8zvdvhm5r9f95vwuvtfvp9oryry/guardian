package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class RealmsButtonProxy extends ButtonWidget {
    private RealmsButton delegate;

    public RealmsButtonProxy(RealmsButton var1, int var2, int var3, int var4, String var5) {
        super(var2, var3, var4, var5);
        this.delegate = var1;
    }

    public RealmsButtonProxy(RealmsButton var1, int var2, int var3, int var4, String var5, int var6, int var7) {
        super(var2, var3, var4, var6, var7, var5);
        this.delegate = var1;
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
    public boolean mouseClicked(Minecraft var1, int var2, int var3) {
        if (super.mouseClicked(var1, var2, var3)) {
            this.delegate.mouseClicked(var2, var3);
        }

        return super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void mouseReleased(int var1, int var2) {
        this.delegate.mouseReleased(var1, var2);
    }

    @Override
    public void renderBackground(Minecraft var1, int var2, int var3) {
        this.delegate.renderBackground(var2, var3);
    }

    public RealmsButton get() {
        return this.delegate;
    }

    @Override
    public int getYImage(boolean var1) {
        return this.delegate.getSuperYImage(var1);
    }

    public int getSuperYImage(boolean var1) {
        return super.getYImage(var1);
    }

    public int getHeight() {
        return this.height;
    }
}

