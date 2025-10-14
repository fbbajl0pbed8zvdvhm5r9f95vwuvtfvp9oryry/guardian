package net.minecraft.world.attribute;

import com.mojang.serialization.Codec;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.ColorHelper;

public interface ColorModifier<Argument> extends EnvironmentAttributeModifier<Integer, Argument> {
    ColorModifier<Integer> ALPHA_BLEND = new ColorModifier<Integer>() {
        public Integer apply(Integer integer, Integer integer2) {
            float f = ColorHelper.getAlphaFloat(integer2);
            if (f == 0.0F) {
                return integer;
            } else {
                return f == 1.0F ? integer2 : ColorHelper.lerp(f, integer, integer2);
            }
        }

        @Override
        public Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> attribute) {
            return Codecs.HEX_ARGB;
        }
    };
    ColorModifier<Integer> ADD = ColorHelper::add;
    ColorModifier<Integer> SUBTRACT = ColorHelper::subtract;
    ColorModifier<Integer> MULTIPLY = ColorHelper::mix;

    @FunctionalInterface
    interface Rgb extends ColorModifier<Integer> {
        @Override
        default Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> attribute) {
            return Codecs.HEX_RGB;
        }
    }
}

