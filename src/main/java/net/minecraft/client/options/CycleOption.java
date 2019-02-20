package net.minecraft.client.options;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;

@Environment(EnvType.CLIENT)
public class CycleOption extends Option {
    private final BiConsumer<GameOptions, Integer> f_24824605;
    private final BiFunction<GameOptions, CycleOption, String> f_48372516;

    public CycleOption(String string, BiConsumer<GameOptions, Integer> biConsumer, BiFunction<GameOptions, CycleOption, String> biFunction) {
        super(string);
        this.f_24824605 = biConsumer;
        this.f_48372516 = biFunction;
    }

    public void m_43844856(GameOptions gameOptions, int i) {
        this.f_24824605.accept(gameOptions, i);
        gameOptions.save();
    }

    @Override
    public ButtonWidget createButton(final GameOptions gameOptions, int i, int j, int k) {
        return new OptionButtonWidget(i, j, k, 20, this, this.m_98884569(gameOptions)) {
            @Override
            public void click(double d, double e) {
                CycleOption.this.m_43844856(gameOptions, 1);
                this.setMessage(CycleOption.this.m_98884569(gameOptions));
            }
        };
    }

    public String m_98884569(GameOptions gameOptions) {
        return this.f_48372516.apply(gameOptions, this);
    }
}

