package net.minecraft.server.dialog.input;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;

public record NumberRangeInput(int width, Component label, String labelFormat, NumberRangeInput.RangeInfo rangeInfo) implements InputControl {
    public static final MapCodec<NumberRangeInput> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("width", 200).forGetter(NumberRangeInput::width),
                ComponentSerialization.CODEC.fieldOf("label").forGetter(NumberRangeInput::label),
                Codec.STRING.optionalFieldOf("label_format", "options.generic_value").forGetter(NumberRangeInput::labelFormat),
                NumberRangeInput.RangeInfo.MAP_CODEC.forGetter(NumberRangeInput::rangeInfo)
            )
            .apply(instance, NumberRangeInput::new)
    );

    @Override
    public MapCodec<NumberRangeInput> mapCodec() {
        return MAP_CODEC;
    }

    public Component computeLabel(String string) {
        return Component.translatable(this.labelFormat, this.label, string);
    }

    public record RangeInfo(double start, double end, Optional<Double> initial, int steps) {
        public static final MapCodec<NumberRangeInput.RangeInfo> MAP_CODEC = RecordCodecBuilder.<NumberRangeInput.RangeInfo>mapCodec(
                instance -> instance.group(
                        Codec.DOUBLE.fieldOf("start").forGetter(NumberRangeInput.RangeInfo::start),
                        Codec.DOUBLE.fieldOf("end").forGetter(NumberRangeInput.RangeInfo::end),
                        Codec.DOUBLE.optionalFieldOf("initial").forGetter(NumberRangeInput.RangeInfo::initial),
                        ExtraCodecs.POSITIVE_INT.fieldOf("steps").forGetter(NumberRangeInput.RangeInfo::steps)
                    )
                    .apply(instance, NumberRangeInput.RangeInfo::new)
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

        public double roundToNearestStep(double d) {
            return Math.floor(d * this.steps) / this.steps;
        }

        public double computeScaledValue(double d) {
            double e = this.roundToNearestStep(d);
            return Mth.lerp(e, this.start, this.end);
        }

        public double initialSliderValue() {
            double d = Mth.inverseLerp(this.initial.orElse(this.start), this.start, this.end);
            return this.roundToNearestStep(d);
        }
    }
}

