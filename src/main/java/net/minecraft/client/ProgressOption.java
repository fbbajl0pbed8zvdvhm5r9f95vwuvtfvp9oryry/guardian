package net.minecraft.client;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class ProgressOption extends Option {
    protected final float steps;
    protected final double minValue;
    protected double maxValue;
    private final Function<Options, Double> getter;
    private final BiConsumer<Options, Double> setter;
    private final BiFunction<Options, ProgressOption, Component> toString;

    public ProgressOption(
        String string,
        double d,
        double e,
        float f,
        Function<Options, Double> function,
        BiConsumer<Options, Double> biConsumer,
        BiFunction<Options, ProgressOption, Component> biFunction
    ) {
        super(string);
        this.minValue = d;
        this.maxValue = e;
        this.steps = f;
        this.getter = function;
        this.setter = biConsumer;
        this.toString = biFunction;
    }

    @Override
    public AbstractWidget createButton(Options options, int x, int y, int width) {
        return new SliderButton(options, x, y, width, 20, this);
    }

    public double toPct(double value) {
        return Mth.clamp((this.clamp(value) - this.minValue) / (this.maxValue - this.minValue), 0.0, 1.0);
    }

    public double toValue(double value) {
        return this.clamp(Mth.lerp(Mth.clamp(value, 0.0, 1.0), this.minValue, this.maxValue));
    }

    private double clamp(double value) {
        if (this.steps > 0.0F) {
            value = this.steps * (float)Math.round(value / this.steps);
        }

        return Mth.clamp(value, this.minValue, this.maxValue);
    }

    public double getMinValue() {
        return this.minValue;
    }

    public double getMaxValue() {
        return this.maxValue;
    }

    public void setMaxValue(float value) {
        this.maxValue = value;
    }

    public void set(Options options, double value) {
        this.setter.accept(options, value);
    }

    public double get(Options options) {
        return this.getter.apply(options);
    }

    public Component getMessage(Options options) {
        return this.toString.apply(options, this);
    }
}

