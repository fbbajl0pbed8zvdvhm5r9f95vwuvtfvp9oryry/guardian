package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class OptionSliderWidget extends ButtonWidget {
    protected final GameOptions options;
    protected double value;

    protected OptionSliderWidget(int i, int j, int k, int l, double d) {
        this(Minecraft.getInstance().options, i, j, k, l, d);
    }

    protected OptionSliderWidget(GameOptions gameOptions, int i, int j, int k, int l, double d) {
        super(i, j, k, l, "");
        this.options = gameOptions;
        this.value = d;
    }

    @Override
    protected int getYImage(boolean bl) {
        return 0;
    }

    @Override
    protected String m_44969667() {
        return I18n.translate("gui.narrate.slider", this.getMessage());
    }

    @Override
    protected void renderBackground(Minecraft minecraft, int i, int j) {
        minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawTexture(this.x + (int)(this.value * (this.width - 8)), this.y, 0, 66, 4, 20);
        this.drawTexture(this.x + (int)(this.value * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (i == 0) {
            boolean bl = this.isMouseOver(d, e);
            if (bl) {
                this.playClickSound(Minecraft.getInstance().getSoundManager());
                this.m_06980439(d);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 263) {
            double d = this.value;
            double e = 1.0 / (this.width - 8);
            this.value = MathHelper.clamp(this.value - e, 0.0, 1.0);
            if (d != this.value) {
                this.m_10325391();
            }

            this.update();
        } else if (i == 262) {
            double f = this.value;
            double g = 1.0 / (this.width - 8);
            this.value = MathHelper.clamp(this.value + g, 0.0, 1.0);
            if (f != this.value) {
                this.m_10325391();
            }

            this.update();
        }

        return false;
    }

    private void m_06980439(double d) {
        double e = this.value;
        this.value = MathHelper.clamp((d - (this.x + 4)) / (this.width - 8), 0.0, 1.0);
        if (e != this.value) {
            this.m_10325391();
        }

        this.update();
    }

    @Override
    protected void drag(double d, double e, double f, double g) {
        this.m_06980439(d);
        super.drag(d, e, f, g);
    }

    @Override
    public void playClickSound(SoundManager soundManager) {
    }

    @Override
    public void release(double d, double e) {
        super.playClickSound(Minecraft.getInstance().getSoundManager());
    }

    protected abstract void update();

    protected abstract void m_10325391();
}

