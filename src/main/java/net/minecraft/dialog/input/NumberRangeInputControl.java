package net.minecraft.dialog.input;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;

public record NumberRangeInputControl(int width, Text label, String labelFormat, NumberRangeInputControl.RangeInfo rangeInfo) implements InputControl {
    public static final MapCodec<NumberRangeInputControl> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codecs.POSITIVE_INT.optionalFieldOf("width", 200).forGetter(NumberRangeInputControl::width),
                TextCodecs.CODEC.fieldOf("label").forGetter(NumberRangeInputControl::label),
                Codec.STRING.optionalFieldOf("label_format", "options.generic_value").forGetter(NumberRangeInputControl::labelFormat),
                NumberRangeInputControl.RangeInfo.CODEC.forGetter(NumberRangeInputControl::rangeInfo)
            )
            .apply(instance, NumberRangeInputControl::new)
    );

    @Override
    public MapCodec<NumberRangeInputControl> getCodec() {
        return CODEC;
    }

    public Text getFormattedLabel(String value) {
        return Text.translatable(this.labelFormat, this.label, value);
    }

    public record RangeInfo(double start, double end, Optional<Double> initial, int steps) {
        public static final MapCodec<NumberRangeInputControl.RangeInfo> CODEC = RecordCodecBuilder.<NumberRangeInputControl.RangeInfo>mapCodec(
                instance -> instance.group(
                        Codec.DOUBLE.fieldOf("start").forGetter(NumberRangeInputControl.RangeInfo::start),
                        Codec.DOUBLE.fieldOf("end").forGetter(NumberRangeInputControl.RangeInfo::end),
                        Codec.DOUBLE.optionalFieldOf("initial").forGetter(NumberRangeInputControl.RangeInfo::initial),
                        Codecs.POSITIVE_INT.fieldOf("steps").forGetter(NumberRangeInputControl.RangeInfo::steps)
                    )
                    .apply(instance, NumberRangeInputControl.RangeInfo::new)
            )
            .validate(rangeInfo -> {
                if (rangeInfo.initial.isPresent()) {
                    double d = rangeInfo.initial.get();
                    double e = Math.min(rangeInfo.start, rangeInfo.end);
                    double f = Math.max(rangeInfo.start, rangeInfo.end);
                    if (d < e || d > f) {
                        return DataResult.error(() -> "Initial value " + d + " is outside of range [" + e + ", " + f + "]");
                    }
                }

                return DataResult.success(rangeInfo);
            });

        public double roundToStep(double value) {
            return Math.floor(value * this.steps) / this.steps;
        }

        public double lerp(double value) {
            double d = this.roundToStep(value);
            return MathHelper.lerp(d, this.start, this.end);
        }

        public double getInitialValue() {
            double d = MathHelper.getLerpProgress(this.initial.orElse(this.start), this.start, this.end);
            return this.roundToStep(d);
        }
    }
}

