package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.Option;

@Environment(EnvType.CLIENT)
public abstract class OptionButtonWidget extends ButtonWidget {
    private final Option option;

    protected OptionButtonWidget(int i, int j, int k, int l, Option option, String string) {
        super(i, j, k, l, string);
        this.option = option;
    }
}

