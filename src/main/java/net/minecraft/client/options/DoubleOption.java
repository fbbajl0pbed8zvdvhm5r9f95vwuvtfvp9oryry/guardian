package net.minecraft.client.options;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DoubleOptionSliderWidget;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class DoubleOption extends Option {
    protected final float steps;
    protected final double minValue;
    protected double maxValue;
    private final Function<GameOptions, Double> getter;
    private final BiConsumer<GameOptions, Double> setter;
    private final BiFunction<GameOptions, DoubleOption, String> toString;

    public DoubleOption(
        String string,
        double d,
        double e,
        float f,
        Function<GameOptions, Double> function,
        BiConsumer<GameOptions, Double> biConsumer,
        BiFunction<GameOptions, DoubleOption, String> biFunction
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
    public ButtonWidget createButton(GameOptions gameOptions, int i, int j, int k) {
        return new DoubleOptionSliderWidget(gameOptions, i, j, k, 20, this);
    }

    public double m_5398811(double d) {
        return MathHelper.clamp((this.m_3724128(d) - this.minValue) / (this.maxValue - this.minValue), 0.0, 1.0);
    }

    public double m_4119319(double d) {
        return this.m_3724128(MathHelper.m_4848186(MathHelper.clamp(d, 0.0, 1.0), this.minValue, this.maxValue));
    }

    private double m_3724128(double d) {
        if (this.steps > 0.0F) {
            d = this.steps * (float)Math.round(d / this.steps);
        }

        return MathHelper.clamp(d, this.minValue, this.maxValue);
    }

    public double getMinValue() {
        return this.minValue;
    }

    public double getMaxValue() {
        return this.maxValue;
    }

    public void setMaxValue(float f) {
        this.maxValue = f;
    }

    public void m_8910637(GameOptions gameOptions, double d) {
        this.setter.accept(gameOptions, d);
    }

    public double m_6175670(GameOptions gameOptions) {
        return this.getter.apply(gameOptions);
    }

    public String asString(GameOptions gameOptions) {
        return this.toString.apply(gameOptions, this);
    }
}

