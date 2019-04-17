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
    protected String getNarrationMessage() {
        return I18n.translate("gui.narrate.slider", this.getMessage());
    }

    @Override
    protected void renderBg(Minecraft minecraft, int i, int j) {
        minecraft.getTextureManager().bind(WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        int k = (this.isHovered() ? 2 : 1) * 20;
        this.blit(this.x + (int)(this.value * (this.width - 8)), this.y, 0, 46 + k, 4, 20);
        this.blit(this.x + (int)(this.value * (this.width - 8)) + 4, this.y, 196, 46 + k, 4, 20);
    }

    @Override
    public void onClick(double d, double e) {
        this.setValueFromMouse(d);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        boolean bl = i == 263;
        if (bl || i == 262) {
            float f = bl ? -1.0F : 1.0F;
            this.setValue(this.value + f / (this.width - 8));
        }

        return false;
    }

    private void setValueFromMouse(double d) {
        this.setValue((d - (this.x + 4)) / (this.width - 8));
    }

    private void setValue(double d) {
        double e = this.value;
        this.value = MathHelper.clamp(d, 0.0, 1.0);
        if (e != this.value) {
            this.applyValue();
        }

        this.updateMessage();
    }

    @Override
    protected void onDrag(double d, double e, double f, double g) {
        this.setValueFromMouse(d);
        super.onDrag(d, e, f, g);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    @Override
    public void onRelease(double d, double e) {
        super.playDownSound(Minecraft.getInstance().getSoundManager());
    }

    protected abstract void updateMessage();

    protected abstract void applyValue();
}

