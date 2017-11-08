package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.realms.RealmsGuiEventListener;

@Environment(EnvType.CLIENT)
public class C_6131253 implements GuiEventListener {
    private final RealmsGuiEventListener f_3655980;

    public C_6131253(RealmsGuiEventListener realmsGuiEventListener) {
        this.f_3655980 = realmsGuiEventListener;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_3655980.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_3655980.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_3655980.mouseDragged(d, e, i, f, g);
    }

    @Override
    public boolean mouseScrolled(double d) {
        return this.f_3655980.mouseScrolled(d);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.f_3655980.keyPressed(i, j, k);
    }

    @Override
    public boolean keyReleased(int i, int j, int k) {
        return this.f_3655980.keyReleased(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.f_3655980.charTyped(c, i);
    }
}

