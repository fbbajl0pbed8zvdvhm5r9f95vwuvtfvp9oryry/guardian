package net.minecraft.client.options;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.unmapped.C_0040056;

@Environment(EnvType.CLIENT)
public class CycleOption extends Option {
    private final BiConsumer<GameOptions, Integer> f_1323379;
    private final BiFunction<GameOptions, CycleOption, String> f_5219861;

    public CycleOption(String string, BiConsumer<GameOptions, Integer> biConsumer, BiFunction<GameOptions, CycleOption, String> biFunction) {
        super(string);
        this.f_1323379 = biConsumer;
        this.f_5219861 = biFunction;
    }

    public void m_3547969(GameOptions gameOptions, int i) {
        this.f_1323379.accept(gameOptions, i);
        gameOptions.save();
    }

    @Override
    public ButtonWidget createButton(GameOptions gameOptions, int i, int j, int k) {
        return new C_0040056(i, j, k, 20, this, this.m_5005098(gameOptions), c_0818095 -> {
            this.m_3547969(gameOptions, 1);
            c_0818095.setMessage(this.m_5005098(gameOptions));
        });
    }

    public String m_5005098(GameOptions gameOptions) {
        return this.f_5219861.apply(gameOptions, this);
    }
}

