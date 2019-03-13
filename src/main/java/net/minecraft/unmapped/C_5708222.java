package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;

@Environment(EnvType.CLIENT)
public abstract class C_5708222<P extends ButtonWidget & C_4446418<?>> {
    public abstract P getProxy();

    public boolean active() {
        return this.getProxy().m_8905958();
    }

    public void active(boolean bl) {
        this.getProxy().m_1812825(bl);
    }

    public boolean isVisible() {
        return this.getProxy().m_6071077();
    }

    public void setVisible(boolean bl) {
        this.getProxy().m_2346325(bl);
    }

    public void render(int i, int j, float f) {
        this.getProxy().render(i, j, f);
    }

    public void blit(int i, int j, int k, int l, int m, int n) {
        this.getProxy().drawTexture(i, j, k, l, m, n);
    }
}

