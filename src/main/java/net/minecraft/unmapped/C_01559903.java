package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class C_01559903 extends ButtonWidget {
    protected final C_01559903.C_55920227 f_19589033;

    public C_01559903(int i, int j, int k, int l, String string, C_01559903.C_55920227 c_55920227) {
        super(i, j, k, l, string);
        this.f_19589033 = c_55920227;
    }

    public void m_83430595() {
        this.f_19589033.m_47938761(this);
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

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.active && this.visible) {
            if (i == 0) {
                boolean bl = this.isMouseOver(d, e);
                if (bl) {
                    this.playClickSound(Minecraft.getInstance().getSoundManager());
                    this.m_83430595();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_55920227 {
        void m_47938761(C_01559903 c_01559903);
    }
}

