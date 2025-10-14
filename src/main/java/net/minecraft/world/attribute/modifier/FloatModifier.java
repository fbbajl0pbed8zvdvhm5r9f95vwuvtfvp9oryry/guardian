package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttribute;

public interface FloatModifier<Argument> extends AttributeModifier<Float, Argument> {
    FloatModifier<FloatWithAlpha> ALPHA_BLEND = new FloatModifier<FloatWithAlpha>() {
        public Float apply(Float float_, FloatWithAlpha floatWithAlpha) {
            return Mth.lerp(floatWithAlpha.alpha(), float_, floatWithAlpha.value());
        }

        @Override
        public Codec<FloatWithAlpha> argumentCodec(EnvironmentAttribute<Float> environmentAttribute) {
            return FloatWithAlpha.CODEC;
        }
    };
    FloatModifier<Float> ADD = Float::sum;
    FloatModifier<Float> SUBTRACT = (FloatModifier.Simple)(float_, float_2) -> float_ - float_2;
    FloatModifier<Float> MULTIPLY = (FloatModifier.Simple)(float_, float_2) -> float_ * float_2;
    FloatModifier<Float> MINIMUM = Math::min;
    FloatModifier<Float> MAXIMUM = Math::max;

    @FunctionalInterface
    interface Simple extends FloatModifier<Float> {
        @Override
        default Codec<Float> argumentCodec(EnvironmentAttribute<Float> environmentAttribute) {
            return Codec.FLOAT;
        }
    }
}

