package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class OptionSliderWidget extends ButtonWidget {
    protected final Minecraft f_1826988;
    protected double value;

    protected OptionSliderWidget(int i, int j, int k, int l, int m, Minecraft minecraft, float f) {
        super(i, j, k, l, m, "");
        this.f_1826988 = minecraft;
        this.value = f;
    }

    @Override
    protected int getYImage(boolean bl) {
        return 0;
    }

    @Override
    protected String m_2303829() {
        return I18n.translate("gui.narrate.slider", this.getMessage());
    }

    @Override
    protected void renderBackground(Minecraft minecraft, int i, int j) {
        minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexture(this.x + (int)(this.value * (this.width - 8)), this.y, 0, 66, 4, 20);
        this.drawTexture(this.x + (int)(this.value * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
    }

    @Override
    public void click(double d, double e) {
        this.m_2770060(d);
    }

    private void m_2770060(double d) {
        double e = this.value;
        this.value = MathHelper.clamp((d - (this.x + 4)) / (this.width - 8), 0.0, 1.0);
        if (e != this.value) {
            this.m_8748433();
        }

        this.update();
    }

    @Override
    protected void drag(double d, double e, double f, double g) {
        this.m_2770060(d);
        super.drag(d, e, f, g);
    }

    @Override
    public void playClickSound(SoundManager soundManager) {
    }

    @Override
    public void release(double d, double e) {
        super.playClickSound(this.f_1826988.getSoundManager());
    }

    protected abstract void update();

    protected abstract void m_8748433();
}

