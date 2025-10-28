package net.minecraft.world.attribute.modifier;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.attribute.EnvironmentAttribute;

public interface ColorModifier<Argument> extends AttributeModifier<Integer, Argument> {
    ColorModifier<Integer> ALPHA_BLEND = new ColorModifier<Integer>() {
        public Integer apply(Integer integer, Integer integer2) {
            return ARGB.alphaBlend(integer, integer2);
        }

        @Override
        public Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> environmentAttribute) {
            return ExtraCodecs.STRING_ARGB_COLOR;
        }
    };
    ColorModifier<Integer> ADD = ARGB::addRgb;
    ColorModifier<Integer> SUBTRACT = ARGB::subtractRgb;
    ColorModifier<Integer> MULTIPLY = ARGB::multiply;
    ColorModifier<Integer> MULTIPLY_ARGB = ARGB::multiply;

    @FunctionalInterface
    interface ArgbModifier extends ColorModifier<Integer> {
        @Override
        default Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> environmentAttribute) {
            return Codec.either(ExtraCodecs.STRING_ARGB_COLOR, ExtraCodecs.RGB_COLOR_CODEC)
                .xmap(Either::unwrap, integer -> ARGB.alpha(integer) == 255 ? Either.right(integer) : Either.left(integer));
        }
    }

    @FunctionalInterface
    interface RgbModifier extends ColorModifier<Integer> {
        @Override
        default Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> environmentAttribute) {
            return ExtraCodecs.STRING_RGB_COLOR;
        }
    }
}

