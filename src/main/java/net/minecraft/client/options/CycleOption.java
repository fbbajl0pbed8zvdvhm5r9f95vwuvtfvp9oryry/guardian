package net.minecraft.client.options;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.unmapped.C_10331675;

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
    public ButtonWidget createButton(GameOptions gameOptions, int i, int j, int k) {
        return new C_10331675(i, j, k, 20, this, this.m_98884569(gameOptions), c_01559903 -> {
            this.m_43844856(gameOptions, 1);
            c_01559903.setMessage(this.m_98884569(gameOptions));
        });
    }

    public String m_98884569(GameOptions gameOptions) {
        return this.f_48372516.apply(gameOptions, this);
    }
}

