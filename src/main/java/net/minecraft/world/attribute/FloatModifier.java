package net.minecraft.world.attribute;

import com.mojang.serialization.Codec;
import net.minecraft.util.math.MathHelper;

public interface FloatModifier<Argument> extends EnvironmentAttributeModifier<Float, Argument> {
    FloatModifier<BlendArgument> ALPHA_BLEND = new FloatModifier<BlendArgument>() {
        public Float apply(Float float_, BlendArgument blendArgument) {
            return MathHelper.lerp(blendArgument.alpha(), float_, blendArgument.value());
        }

        @Override
        public Codec<BlendArgument> argumentCodec(EnvironmentAttribute<Float> attribute) {
            return BlendArgument.CODEC;
        }
    };
    FloatModifier<Float> ADD = Float::sum;
    FloatModifier<Float> SUBTRACT = (FloatModifier.Binary)(a, b) -> a - b;
    FloatModifier<Float> MULTIPLY = (FloatModifier.Binary)(a, b) -> a * b;
    FloatModifier<Float> MINIMUM = Math::min;
    FloatModifier<Float> MAXIMUM = Math::max;

    @FunctionalInterface
    interface Binary extends FloatModifier<Float> {
        @Override
        default Codec<Float> argumentCodec(EnvironmentAttribute<Float> attribute) {
            return Codec.FLOAT;
        }
    }
}

