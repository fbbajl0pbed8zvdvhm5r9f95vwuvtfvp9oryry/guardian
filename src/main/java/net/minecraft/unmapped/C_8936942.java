package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class C_8936942 extends ButtonWidget {
    public C_8936942(int i, int j, int k, int l, String string) {
        super(i, j, k, l, string);
    }

    public abstract void onPress();

    @Override
    public void onClick(double d, double e) {
        this.onPress();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (!this.active || !this.visible) {
            return false;
        }

        if (i != 257 && i != 32 && i != 335) {
            return false;
        }

        this.playDownSound(Minecraft.getInstance().getSoundManager());
        this.onPress();
        return true;
    }
}

