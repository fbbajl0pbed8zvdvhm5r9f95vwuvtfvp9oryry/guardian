package net.minecraft.client.gui.components;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Options;
import net.minecraft.client.ProgressOption;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public class SliderButton extends AbstractOptionSliderButton implements TooltipAccessor {
    private final ProgressOption option;
    private final List<FormattedCharSequence> tooltip;

    public SliderButton(Options options, int x, int y, int width, int height, ProgressOption progressOption, List<FormattedCharSequence> tooltip) {
        super(options, x, y, width, height, (float)progressOption.toPct(progressOption.get(options)));
        this.option = progressOption;
        this.tooltip = tooltip;
        this.updateMessage();
    }

    @Override
    protected void applyValue() {
        this.option.set(this.options, this.option.toValue(this.value));
        this.options.save();
    }

    @Override
    protected void updateMessage() {
        this.setMessage(this.option.getMessage(this.options));
    }

    @Override
    public List<FormattedCharSequence> getTooltip() {
        return this.tooltip;
    }
}

