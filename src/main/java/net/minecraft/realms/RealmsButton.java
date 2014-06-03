package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public class RealmsButton extends ButtonWidget {
    public RealmsButton(int var1, int var2, int var3, String var4) {
        super(var1, var2, var3, var4);
    }

    public RealmsButton(int var1, int var2, int var3, int var4, int var5, String var6) {
        super(var1, var2, var3, var4, var5, var6);
    }

    public int method_6720() {
        return super.id;
    }

    public boolean active() {
        return super.active;
    }

    public void active(boolean var1) {
        super.active = var1;
    }

    public void msg(String var1) {
        super.msg = var1;
    }

    @Override
    public int getWidth() {
        return super.getWidth();
    }

    public int method_6722() {
        return super.y;
    }
}

