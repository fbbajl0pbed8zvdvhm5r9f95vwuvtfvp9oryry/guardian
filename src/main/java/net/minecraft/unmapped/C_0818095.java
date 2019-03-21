package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class C_0818095 extends ButtonWidget {
    protected final C_0818095.C_6298894 onPress;

    public C_0818095(int i, int j, int k, int l, String string, C_0818095.C_6298894 c_6298894) {
        super(i, j, k, l, string);
        this.onPress = c_6298894;
    }

    public void onPress() {
        this.onPress.onPress(this);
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

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.active && this.visible) {
            if (i == 0) {
                boolean bl = this.clicked(d, e);
                if (bl) {
                    this.playDownSound(Minecraft.getInstance().getSoundManager());
                    this.onPress();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_6298894 {
        void onPress(C_0818095 c_0818095);
    }
}

