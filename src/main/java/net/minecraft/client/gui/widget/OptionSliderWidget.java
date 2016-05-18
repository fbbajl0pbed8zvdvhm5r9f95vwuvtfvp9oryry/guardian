package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class OptionSliderWidget extends ButtonWidget {
    private float value = 1.0F;
    public boolean dragging;
    private final GameOptions.Option option;
    private final float min;
    private final float max;

    public OptionSliderWidget(int i, int j, int k, GameOptions.Option option) {
        this(i, j, k, option, 0.0F, 1.0F);
    }

    public OptionSliderWidget(int i, int j, int k, GameOptions.Option option, float f, float g) {
        super(i, j, k, 150, 20, "");
        this.option = option;
        this.min = f;
        this.max = g;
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
                this.value = MathHelper.clamp(this.value, 0.0F, 1.0F);
                float f = this.option.denormalize(this.value);
                minecraft.options.set(this.option, f);
                this.value = this.option.normalize(f);
                this.message = minecraft.options.getAsString(this.option);
            }

            minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(this.x + (int)(this.value * (this.width - 8)), this.y, 0, 66, 4, 20);
            this.drawTexture(this.x + (int)(this.value * (this.width - 8)) + 4, this.y, 196, 66, 4, 20);
        }
    }

    @Override
    public boolean mouseClicked(Minecraft minecraft, int i, int j) {
        if (super.mouseClicked(minecraft, i, j)) {
            this.value = (float)(i - (this.x + 4)) / (this.width - 8);
            this.value = MathHelper.clamp(this.value, 0.0F, 1.0F);
            minecraft.options.set(this.option, this.option.denormalize(this.value));
            this.message = minecraft.options.getAsString(this.option);
            this.dragging = true;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int i, int j) {
        this.dragging = false;
    }
}

