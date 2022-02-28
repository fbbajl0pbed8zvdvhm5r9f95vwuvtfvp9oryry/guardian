package net.minecraft.client;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class LogaritmicProgressOption extends ProgressOption {
    public LogaritmicProgressOption(
        String captionKey,
        double minValue,
        double maxValue,
        float steps,
        Function<Options, Double> getter,
        BiConsumer<Options, Double> setter,
        BiFunction<Options, ProgressOption, Component> toString
    ) {
        super(captionKey, minValue, maxValue, steps, getter, setter, toString);
    }

    @Override
    public double toPct(double value) {
        return Math.log(value / this.minValue) / Math.log(this.maxValue / this.minValue);
    }

    @Override
    public double toValue(double value) {
        return this.minValue * Math.pow(Math.E, Math.log(this.maxValue / this.minValue) * value);
    }
}

