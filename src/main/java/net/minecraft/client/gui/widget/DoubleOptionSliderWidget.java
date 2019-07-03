package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.DoubleOption;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class DoubleOptionSliderWidget extends OptionSliderWidget {
    private final DoubleOption option;

    public DoubleOptionSliderWidget(GameOptions gameOptions, int i, int j, int k, int l, DoubleOption doubleOption) {
        super(gameOptions, i, j, k, l, (float)doubleOption.m_5398811(doubleOption.m_6175670(gameOptions)));
        this.option = doubleOption;
        this.updateMessage();
    }

    @Override
    protected void applyValue() {
        this.option.m_8910637(this.options, this.option.m_4119319(this.value));
        this.options.save();
    }

    @Override
    protected void updateMessage() {
        this.setMessage(this.option.asString(this.options));
    }
}

