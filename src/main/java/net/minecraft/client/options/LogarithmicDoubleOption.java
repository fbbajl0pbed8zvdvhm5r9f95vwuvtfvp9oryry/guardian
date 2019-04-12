package net.minecraft.client.options;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LogarithmicDoubleOption extends DoubleOption {
    public LogarithmicDoubleOption(
        String string,
        double d,
        double e,
        float f,
        Function<GameOptions, Double> function,
        BiConsumer<GameOptions, Double> biConsumer,
        BiFunction<GameOptions, DoubleOption, String> biFunction
    ) {
        super(string, d, e, f, function, biConsumer, biFunction);
    }

    @Override
    public double m_33125844(double d) {
        return Math.log(d / this.minValue) / Math.log(this.maxValue / this.minValue);
    }

    @Override
    public double m_12116496(double d) {
        return this.minValue * Math.pow(Math.E, Math.log(this.maxValue / this.minValue) * d);
    }
}

