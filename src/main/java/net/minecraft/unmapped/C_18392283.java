package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class C_18392283 extends ButtonWidget {
    public C_18392283(int i, int j, int k, int l, String string) {
        super(i, j, k, l, string);
    }

    public abstract void m_83430595();

    @Override
    public void m_15978786(double d, double e) {
        this.m_83430595();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (!this.active || !this.visible) {
            return false;
        }

        if (i != 257 && i != 32 && i != 335) {
            return false;
        }

        this.playClickSound(Minecraft.getInstance().getSoundManager());
        this.m_83430595();
        return true;
    }
}

