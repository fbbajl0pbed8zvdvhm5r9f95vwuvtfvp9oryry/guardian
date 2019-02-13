package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class DoubleOptionSliderWidget extends OptionSliderWidget {
    private final GameOptions.Option option;

    public DoubleOptionSliderWidget(Minecraft minecraft, int i, int j, int k, GameOptions.Option option) {
        this(minecraft, i, j, k, 150, 20, option);
    }

    public DoubleOptionSliderWidget(Minecraft minecraft, int i, int j, int k, int l, int m, GameOptions.Option option) {
        super(i, j, k, l, m, minecraft, (float)option.normalize(minecraft.options.getFloat(option)));
        this.option = option;
        this.update();
    }

    @Override
    public void renderButton(int i, int j, float f) {
        if (this.option == GameOptions.Option.FULLSCREEN_RESOLUTION) {
            this.update();
        }

        super.renderButton(i, j, f);
    }

    @Override
    protected void m_8748433() {
        GameOptions gameOptions = this.f_1826988.options;
        gameOptions.set(this.option, this.option.denormalize(this.value));
        gameOptions.save();
    }

    @Override
    protected void update() {
        this.setMessage(this.f_1826988.options.getAsString(this.option));
    }
}

