package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class OptionSliderWidget extends ButtonWidget {
    private double value = 1.0;
    public boolean dragging;
    private final GameOptions.Option option;
    private final double min;
    private final double max;

    public OptionSliderWidget(int i, int j, int k, GameOptions.Option option) {
        this(i, j, k, option, 0.0, 1.0);
    }

    public OptionSliderWidget(int i, int j, int k, GameOptions.Option option, double d, double e) {
        this(i, j, k, 150, 20, option, d, e);
    }

    public OptionSliderWidget(int i, int j, int k, int l, int m, GameOptions.Option option, double d, double e) {
        super(i, j, k, l, m, "");
        this.option = option;
        this.min = d;
        this.max = e;
        Minecraft minecraft = Minecraft.getInstance();
        this.value = option.normalize(minecraft.options.getFloat(option));
        this.message = minecraft.options.getAsString(option);
    }

    @Override
    protected int getYImage(boolean bl) {
        return 0;
    }

    @Override
    protected void renderBackground(Minecraft minecraft, int i, int j) {
        if (this.visible) {
            if (this.dragging) {
                this.value = (float)(i - (this.x + 4)) / (this.width - 8);
                this.value = MathHelper.clamp(this.value, 0.0, 1.0);
            }

            if (this.dragging || this.option == GameOptions.Option.FULLSCREEN_RESOLUTION) {
                double d = this.option.denormalize(this.value);
                minecraft.options.set(this.option, d);
                this.value = this.option.normalize(d);
                this.message = minecraft.options.getAsString(this.option);
            }

            minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.value * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.value * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public final void click(double d, double e) {
        this.value = (d - (this.x + 4)) / (this.width - 8);
        this.value = MathHelper.clamp(this.value, 0.0, 1.0);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.set(this.option, this.option.denormalize(this.value));
        this.message = minecraft.options.getAsString(this.option);
        this.dragging = true;
    }

    @Override
    public void release(double d, double e) {
        this.dragging = false;
    }
}

