package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class C_0818095 extends ButtonWidget {
    public C_0818095(int i, int j, String string) {
        super(i, j, string);
    }

    public C_0818095(int i, int j, int k, int l, String string) {
        super(i, j, k, l, string);
    }

    public abstract void m_9319498();

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (!this.active || !this.visible) {
            return false;
        }

        if (i != 257 && i != 32 && i != 335) {
            return false;
        }

        this.playClickSound(Minecraft.getInstance().getSoundManager());
        this.m_9319498();
        return true;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.active && this.visible) {
            if (i == 0) {
                boolean bl = this.isMouseOver(d, e);
                if (bl) {
                    this.playClickSound(Minecraft.getInstance().getSoundManager());
                    this.m_9319498();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }
}

