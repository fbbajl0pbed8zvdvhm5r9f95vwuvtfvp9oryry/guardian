package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.DoubleOption;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;

@Environment(EnvType.CLIENT)
public class DoubleOptionSliderWidget extends OptionSliderWidget {
    private final DoubleOption option;

    public DoubleOptionSliderWidget(GameOptions gameOptions, int i, int j, int k, int l, DoubleOption doubleOption) {
        super(gameOptions, i, j, k, l, (float)doubleOption.m_33125844(doubleOption.m_45739383(gameOptions)));
        this.option = doubleOption;
        this.update();
    }

    @Override
    public void renderButton(int i, int j, float f) {
        if (this.option == Option.f_16117511) {
            this.update();
        }

        super.renderButton(i, j, f);
    }

    @Override
    protected void m_10325391() {
        this.option.m_61639644(this.options, this.option.m_12116496(this.value));
        this.options.save();
    }

    @Override
    protected void update() {
        this.setMessage(this.option.asString(this.options));
    }
}

