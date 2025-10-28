package net.minecraft.world.attribute;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.ColorHelper;

public interface ColorModifier<Argument> extends EnvironmentAttributeModifier<Integer, Argument> {
    ColorModifier<Integer> ALPHA_BLEND = new ColorModifier<Integer>() {
        public Integer apply(Integer integer, Integer integer2) {
            return ColorHelper.alphaBlend(integer, integer2);
        }

        @Override
        public Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> attribute) {
            return Codecs.HEX_ARGB;
        }
    };
    ColorModifier<Integer> ADD = ColorHelper::add;
    ColorModifier<Integer> SUBTRACT = ColorHelper::subtract;
    ColorModifier<Integer> MULTIPLY_RGB = ColorHelper::mix;
    ColorModifier<Integer> MULTIPLY_ARGB = ColorHelper::mix;

    @FunctionalInterface
    interface Argb extends ColorModifier<Integer> {
        @Override
        default Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> attribute) {
            return Codec.either(Codecs.HEX_ARGB, Codecs.RGB)
                .xmap(Either::unwrap, argb -> ColorHelper.getAlpha(argb) == 255 ? Either.right(argb) : Either.left(argb));
        }
    }

    @FunctionalInterface
    interface Rgb extends ColorModifier<Integer> {
        @Override
        default Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> attribute) {
            return Codecs.HEX_RGB;
        }
    }
}

